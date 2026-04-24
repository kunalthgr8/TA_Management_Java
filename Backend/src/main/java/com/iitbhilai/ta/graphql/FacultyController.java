package com.iitbhilai.ta.graphql;

import com.iitbhilai.ta.domain.faculty.Course;
import com.iitbhilai.ta.dto.auth.AuthResponse;
import com.iitbhilai.ta.dto.auth.LoginRequest;
import com.iitbhilai.ta.dto.auth.RegisterFacultyRequest;
import com.iitbhilai.ta.service.auth.AuthService;
import com.iitbhilai.ta.service.faculty.CourseService;
import com.iitbhilai.ta.service.ta.TAAllocationService;
import lombok.RequiredArgsConstructor;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

@Controller
@RequiredArgsConstructor
public class FacultyController {

    private final CourseService courseService;
    private final AuthService authService;
    private final TAAllocationService allocationService;

    // ─── Queries ────────────────────────────────────────────────────────────────

    @QueryMapping
    public List<Course> getCourses(@Argument String facultyIdNumber) {
        return courseService.getCoursesByFaculty(facultyIdNumber);
    }

    @QueryMapping
    public Course getCourseByCode(@Argument String courseCode, @Argument String facultyIdNumber) {
        return courseService.getCourseByCode(courseCode, facultyIdNumber);
    }

    @QueryMapping
    public List<String> getTAsByCourse(@Argument String courseCode, @Argument String facultyIdNumber) {
        return courseService.getTAsByCourseCode(courseCode, facultyIdNumber);
    }

    /**
     * Returns ML-ranked available TAs for a course (async, cached).
     */
    @QueryMapping
    public CompletableFuture<List<String>> getRankedTAsForCourse(@Argument String courseCode,
                                                                  @Argument String facultyIdNumber) {
        String skills = courseService.getCourseSkillsAsString(courseCode, facultyIdNumber);
        return allocationService.getRankedAvailableTAs(skills, courseCode);
    }

    // ─── Mutations ───────────────────────────────────────────────────────────────

    @MutationMapping
    public AuthResponse registerFaculty(@Argument Map<String, String> input) {
        return authService.registerFaculty(new RegisterFacultyRequest(
                input.get("idNumber"), input.get("name"), input.get("email"),
                input.get("password"), input.get("phoneNumber")
        ));
    }

    @MutationMapping
    public AuthResponse loginFaculty(@Argument Map<String, String> input) {
        return authService.login(new LoginRequest(
                input.get("idNumber"), input.get("password"), "FACULTY"
        ));
    }

    @MutationMapping
    public Course addCourse(@Argument Map<String, Object> input) {
        return courseService.addCourse(
                (String) input.get("facultyIdNumber"),
                (String) input.get("courseName"),
                (String) input.get("courseCode"),
                (String) input.get("semester"),
                (List<String>) input.getOrDefault("skills", List.of())
        );
    }

    @MutationMapping
    public Course addTAToCourse(@Argument String facultyIdNumber,
                                @Argument String courseCode,
                                @Argument String taIdNumber) {
        // Also assign course to TA's approved list
        allocationService.assignTAToCourse(taIdNumber, courseCode);
        return courseService.addTAToCourse(facultyIdNumber, courseCode, taIdNumber);
    }

    @MutationMapping
    public boolean deleteCourse(@Argument String courseCode, @Argument String facultyIdNumber) {
        courseService.deleteCourse(courseCode, facultyIdNumber);
        return true;
    }
}
