package com.iitbhilai.ta.service.faculty;

import com.iitbhilai.ta.domain.faculty.Course;
import com.iitbhilai.ta.domain.faculty.CourseStatus;
import com.iitbhilai.ta.domain.faculty.Faculty;
import com.iitbhilai.ta.exception.AppException;
import com.iitbhilai.ta.exception.ResourceNotFoundException;
import com.iitbhilai.ta.repository.CourseRepository;
import com.iitbhilai.ta.repository.FacultyRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class CourseService {

    private final CourseRepository courseRepository;
    private final FacultyRepository facultyRepository;

    public Course addCourse(String facultyIdNumber, String courseName, String courseCode,
                            String semester, List<String> skills) {
        // Validate faculty exists
        facultyRepository.findByIdNumber(facultyIdNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Faculty not found: " + facultyIdNumber));

        if (courseRepository.existsByCourseCodeAndFacultyIdNumber(courseCode, facultyIdNumber)) {
            throw new AppException("Course already exists for this faculty", HttpStatus.CONFLICT);
        }

        Course course = Course.builder()
                .facultyIdNumber(facultyIdNumber.toLowerCase())
                .courseName(courseName)
                .courseCode(courseCode.toUpperCase())
                .semester(semester)
                .skills(skills)
                .build();

        log.info("Course added: {} by faculty {}", courseCode, facultyIdNumber);
        return courseRepository.save(course);
    }

    @Cacheable(value = "courseDetails", key = "#courseCode + ':' + #facultyIdNumber")
    public Course getCourseByCode(String courseCode, String facultyIdNumber) {
        return courseRepository.findByCourseCodeAndFacultyIdNumber(courseCode.toUpperCase(), facultyIdNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found: " + courseCode));
    }

    public List<Course> getCoursesByFaculty(String facultyIdNumber) {
        return courseRepository.findByFacultyIdNumber(facultyIdNumber.toLowerCase());
    }

    @CacheEvict(value = "courseDetails", key = "#courseCode + ':' + #facultyIdNumber")
    public Course addTAToCourse(String facultyIdNumber, String courseCode, String taIdNumber) {
        Course course = getCourseByCode(courseCode, facultyIdNumber);

        if (course.getSelectedTAs().contains(taIdNumber)) {
            throw new AppException("TA is already on this course", HttpStatus.CONFLICT);
        }

        course.getSelectedTAs().add(taIdNumber.toLowerCase());
        course.setStatus(CourseStatus.TA_ASSIGNED);
        log.info("TA {} added to course {}", taIdNumber, courseCode);
        return courseRepository.save(course);
    }

    @CacheEvict(value = "courseDetails", key = "#courseCode + ':' + #facultyIdNumber")
    public void deleteCourse(String courseCode, String facultyIdNumber) {
        Course course = getCourseByCode(courseCode, facultyIdNumber);
        courseRepository.delete(course);
        log.info("Course deleted: {} by faculty {}", courseCode, facultyIdNumber);
    }

    public List<String> getTAsByCourseCode(String courseCode, String facultyIdNumber) {
        return getCourseByCode(courseCode, facultyIdNumber).getSelectedTAs();
    }

    public String getCourseSkillsAsString(String courseCode, String facultyIdNumber) {
        Course course = getCourseByCode(courseCode, facultyIdNumber);
        return String.join(", ", course.getSkills());
    }
}
