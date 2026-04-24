package com.iitbhilai.ta.service.ta;

import com.iitbhilai.ta.domain.ta.TA;
import com.iitbhilai.ta.events.TAAllocatedEvent;
import com.iitbhilai.ta.exception.AppException;
import com.iitbhilai.ta.repository.TARepository;
import com.iitbhilai.ta.service.ml.MLRecommendationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@Service
@RequiredArgsConstructor
@Slf4j
public class TAAllocationService {

    private final MLRecommendationService mlRecommendationService;
    private final TARepository taRepository;
    private final ApplicationEventPublisher eventPublisher;

    private static final int MAX_COURSES_PER_TA = 2;

    /**
     * Async: Calls ML service, then filters for available TAs.
     * Runs on virtual thread executor - non-blocking.
     */
    @Async("virtualExecutor")
    public CompletableFuture<List<String>> getRankedAvailableTAs(String courseSkills, String courseCode) {
        log.info("Starting async TA ranking for course skills: {}", courseSkills);

        return mlRecommendationService.getRankedTAs(courseSkills)
                .thenApply(rankedIds -> {
                    // Filter TAs not already at capacity and not already in this course
                    List<String> available = rankedIds.stream()
                            .filter(id -> {
                                return taRepository.findByIdNumber(id)
                                        .map(ta -> ta.getApproved().size() < MAX_COURSES_PER_TA
                                                && !ta.getApproved().contains(courseCode))
                                        .orElse(false);
                            })
                            .toList();

                    log.info("Ranked {} available TAs for course {}", available.size(), courseCode);
                    return available;
                })
                .exceptionally(ex -> {
                    log.error("TA ranking failed, using fallback: {}", ex.getMessage());
                    return fallbackRanking(courseCode);
                });
    }

    /**
     * Assign a TA to a course.
     * Publishes event for downstream async processing (notifications, etc.)
     */
    public void assignTAToCourse(String taIdNumber, String courseCode) {
        TA ta = taRepository.findByIdNumber(taIdNumber)
                .orElseThrow(() -> new AppException("TA not found: " + taIdNumber, HttpStatus.NOT_FOUND));

        if (ta.getApproved().contains(courseCode)) {
            throw new AppException("TA is already assigned to this course", HttpStatus.CONFLICT);
        }
        if (ta.getApproved().size() >= MAX_COURSES_PER_TA) {
            throw new AppException("TA has reached maximum course assignments (" + MAX_COURSES_PER_TA + ")", HttpStatus.CONFLICT);
        }

        ta.getApproved().add(courseCode);
        taRepository.save(ta);

        // Publish event for async downstream processing
        eventPublisher.publishEvent(new TAAllocatedEvent(this, taIdNumber, courseCode));
        log.info("TA {} assigned to course {}", taIdNumber, courseCode);
    }

    private List<String> fallbackRanking(String courseCode) {
        return taRepository.findTAsNotAssignedToCourse(courseCode)
                .stream()
                .sorted((a, b) -> Integer.compare(a.getApproved().size(), b.getApproved().size()))
                .map(TA::getIdNumber)
                .toList();
    }
}
