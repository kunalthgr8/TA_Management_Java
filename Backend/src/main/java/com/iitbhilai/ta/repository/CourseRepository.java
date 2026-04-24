package com.iitbhilai.ta.repository;

import com.iitbhilai.ta.domain.faculty.Course;
import com.iitbhilai.ta.domain.faculty.CourseStatus;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CourseRepository extends MongoRepository<Course, String> {

    List<Course> findByFacultyIdNumber(String facultyIdNumber);

    Optional<Course> findByCourseCodeAndFacultyIdNumber(String courseCode, String facultyIdNumber);

    Optional<Course> findByCourseCode(String courseCode);

    boolean existsByCourseCodeAndFacultyIdNumber(String courseCode, String facultyIdNumber);

    List<Course> findByFacultyIdNumberAndStatus(String facultyIdNumber, CourseStatus status);
}
