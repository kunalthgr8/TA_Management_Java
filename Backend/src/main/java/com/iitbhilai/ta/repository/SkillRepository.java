package com.iitbhilai.ta.repository;

import com.iitbhilai.ta.domain.ta.Skill;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SkillRepository extends MongoRepository<Skill, String> {
    Optional<Skill> findByTaIdNumber(String taIdNumber);
    void deleteByTaIdNumber(String taIdNumber);
}
