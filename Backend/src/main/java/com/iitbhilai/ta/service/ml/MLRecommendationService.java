package com.iitbhilai.ta.service.ml;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

@Service
@Slf4j
public class MLRecommendationService {

    private final WebClient mlWebClient;

    public MLRecommendationService(@Qualifier("mlWebClient") WebClient mlWebClient) {
        this.mlWebClient = mlWebClient;
    }

    /**
     * Calls the FastAPI ML microservice to get ranked TA IDs for given course skills.
     * Results are cached in Redis for 30 minutes (same skill query returns immediately).
     * Circuit breaker prevents cascade failure if ML service is down.
     */
    @CircuitBreaker(name = "mlService", fallbackMethod = "fallbackGetRankedTAs")
    @Cacheable(value = "mlPredictions", key = "#courseSkills")
    public CompletableFuture<List<String>> getRankedTAs(String courseSkills) {
        log.debug("Calling ML service for skills: {}", courseSkills);

        return mlWebClient.post()
                .uri("/predict")
                .bodyValue(Map.of("course_skills", courseSkills))
                .retrieve()
                .bodyToMono(MLPredictResponse.class)
                .map(MLPredictResponse::rankedIds)
                .doOnNext(ids -> log.info("ML service returned {} ranked TAs", ids.size()))
                .doOnError(e -> log.error("ML service error: {}", e.getMessage()))
                .toFuture();
    }

    /**
     * Fallback: returns empty list when ML service is unavailable.
     * TAAllocationService will use its own DB-based fallback ranking.
     */
    public CompletableFuture<List<String>> fallbackGetRankedTAs(String courseSkills, Throwable t) {
        log.warn("ML service circuit breaker open - using fallback. Reason: {}", t.getMessage());
        return CompletableFuture.completedFuture(List.of());
    }

    // Internal response record
    public record MLPredictResponse(List<String> rankedIds) {}
}
