package com.iitbhilai.ta.repository;

import com.iitbhilai.ta.domain.faculty.Faculty;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface FacultyRepository extends MongoRepository<Faculty, String> {

    Optional<Faculty> findByIdNumber(String idNumber);

    Optional<Faculty> findByEmail(String email);

    boolean existsByIdNumber(String idNumber);

    boolean existsByEmail(String email);

    boolean existsByPhoneNumber(String phoneNumber);
}
