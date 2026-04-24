package com.iitbhilai.ta.repository;

import com.iitbhilai.ta.domain.ta.SocialProfile;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SocialProfileRepository extends MongoRepository<SocialProfile, String> {
    Optional<SocialProfile> findByTaIdNumber(String taIdNumber);
    void deleteByTaIdNumber(String taIdNumber);
}
