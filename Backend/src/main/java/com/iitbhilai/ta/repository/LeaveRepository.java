package com.iitbhilai.ta.repository;

import com.iitbhilai.ta.domain.leave.Leave;
import com.iitbhilai.ta.domain.leave.LeaveStatus;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LeaveRepository extends MongoRepository<Leave, String> {

    List<Leave> findByTaIdNumber(String taIdNumber);

    List<Leave> findByCourseCode(String courseCode);

    List<Leave> findByTaIdNumberAndCourseCode(String taIdNumber, String courseCode);

    List<Leave> findByCourseCodeAndStatus(String courseCode, LeaveStatus status);
}
