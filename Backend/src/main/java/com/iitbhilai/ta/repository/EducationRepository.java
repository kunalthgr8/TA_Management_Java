package com.iitbhilai.ta.repository;

import com.iitbhilai.ta.domain.ta.Education;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EducationRepository extends MongoRepository<Education, String> {
    List<Education> findByTaIdNumber(String taIdNumber);
    void deleteByTaIdNumber(String taIdNumber);
}
