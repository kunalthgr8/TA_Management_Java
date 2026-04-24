package com.iitbhilai.ta.repository;

import com.iitbhilai.ta.domain.ta.TA;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TARepository extends MongoRepository<TA, String> {

    Optional<TA> findByIdNumber(String idNumber);

    Optional<TA> findByEmail(String email);

    boolean existsByIdNumber(String idNumber);

    boolean existsByEmail(String email);

    boolean existsByPhoneNumber(String phoneNumber);

    // Find TAs sorted by fewest course assignments (for fallback ranking)
    @Query(value = "{}", sort = "{ 'approved': 1 }")
    List<TA> findAllOrderByApprovedSizeAsc();

    // Find TAs not yet assigned to a specific course
    @Query("{ 'approved': { $not: { $elemMatch: { $eq: ?0 } } } }")
    List<TA> findTAsNotAssignedToCourse(String courseCode);
}
