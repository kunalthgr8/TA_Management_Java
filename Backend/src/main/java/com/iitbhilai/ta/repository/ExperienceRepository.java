package com.iitbhilai.ta.repository;

import com.iitbhilai.ta.domain.ta.Experience;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ExperienceRepository extends MongoRepository<Experience, String> {
    List<Experience> findByTaIdNumber(String taIdNumber);
    void deleteByTaIdNumber(String taIdNumber);
}
