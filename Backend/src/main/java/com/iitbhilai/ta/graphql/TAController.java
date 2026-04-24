package com.iitbhilai.ta.graphql;

import com.iitbhilai.ta.domain.ta.*;
import com.iitbhilai.ta.dto.auth.*;
import com.iitbhilai.ta.service.auth.AuthService;
import com.iitbhilai.ta.service.ta.TAAllocationService;
import com.iitbhilai.ta.service.ta.TAService;
import com.iitbhilai.ta.service.faculty.CourseService;
import jakarta.validation.Valid;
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
public class TAController {

    private final TAService taService;
    private final TAAllocationService allocationService;
    private final AuthService authService;
    private final CourseService courseService;

    // ─── Queries ────────────────────────────────────────────────────────────────

    @QueryMapping
    public TA getUser(@Argument String idNumber) {
        return taService.findByIdNumber(idNumber);
    }

    /**
     * Returns ranked TA ID list for a course (async - backed by ML service + Redis cache).
     */
    @QueryMapping
    public CompletableFuture<List<String>> getAllUsers(@Argument String courseId) {
        String[] parts = courseId.split(":");  // Format: "courseCode:facultyIdNumber"
        String courseCode = parts[0];
        String facultyIdNumber = parts.length > 1 ? parts[1] : "";
        String skills = courseService.getCourseSkillsAsString(courseCode, facultyIdNumber);
        return allocationService.getRankedAvailableTAs(skills, courseCode);
    }

    @QueryMapping
    public List<String> getUserCourses(@Argument String idNumber) {
        return taService.getTACourses(idNumber);
    }

    @QueryMapping
    public List<Education> getTAEducation(@Argument String idNumber) {
        return taService.getEducation(idNumber);
    }

    @QueryMapping
    public Skill getTASkills(@Argument String idNumber) {
        return taService.getSkills(idNumber);
    }

    @QueryMapping
    public List<Experience> getTAExperience(@Argument String idNumber) {
        return taService.getExperience(idNumber);
    }

    @QueryMapping
    public List<Project> getTAProjects(@Argument String idNumber) {
        return taService.getProjects(idNumber);
    }

    @QueryMapping
    public SocialProfile getTASocialProfile(@Argument String idNumber) {
        return taService.getSocialProfile(idNumber);
    }

    // ─── Mutations ───────────────────────────────────────────────────────────────

    @MutationMapping
    public AuthResponse registerUser(@Argument Map<String, String> input) {
        RegisterTARequest request = new RegisterTARequest(
                input.get("idNumber"), input.get("name"), input.get("email"),
                input.get("password"), input.get("phoneNumber"),
                input.get("gender"), input.get("bio")
        );
        return authService.registerTA(request);
    }

    @MutationMapping
    public AuthResponse loginUser(@Argument Map<String, String> input) {
        LoginRequest request = new LoginRequest(
                input.get("idNumber"), input.get("password"), input.get("userType")
        );
        return authService.login(request);
    }

    @MutationMapping
    public boolean logoutUser(@Argument String idNumber, @Argument String userType) {
        authService.logout(idNumber, userType);
        return true;
    }

    @MutationMapping
    public boolean changePassword(@Argument Map<String, String> input) {
        authService.changePassword(new ChangePasswordRequest(
                input.get("idNumber"), input.get("userType"),
                input.get("oldPassword"), input.get("newPassword")
        ));
        return true;
    }

    @MutationMapping
    public TA updateUser(@Argument Map<String, String> input) {
        return taService.updateTA(
                input.get("idNumber"), input.get("name"),
                input.get("gender"), input.get("bio"), input.get("phoneNumber")
        );
    }

    @MutationMapping
    public boolean deleteUser(@Argument String idNumber) {
        taService.deleteTA(idNumber);
        return true;
    }

    @MutationMapping
    public Education addEducation(@Argument String idNumber, @Argument Map<String, String> input) {
        Education edu = new Education();
        edu.setDegree(input.get("degree"));
        edu.setInstitution(input.get("institution"));
        edu.setFieldOfStudy(input.get("fieldOfStudy"));
        edu.setStartYear(input.get("startYear"));
        edu.setEndYear(input.get("endYear"));
        edu.setGrade(input.get("grade"));
        return taService.addEducation(idNumber, edu);
    }

    @MutationMapping
    public Skill saveSkills(@Argument String idNumber, @Argument Map<String, Object> input) {
        Skill skill = new Skill();
        skill.setPrimarySkills((List<String>) input.get("primarySkills"));
        skill.setSecondarySkills((List<String>) input.getOrDefault("secondarySkills", List.of()));
        skill.setAreaOfSpecialization((String) input.get("areaOfSpecialization"));
        return taService.saveSkills(idNumber, skill);
    }

    @MutationMapping
    public Experience addExperience(@Argument String idNumber, @Argument Map<String, Object> input) {
        Experience exp = new Experience();
        exp.setCompany((String) input.get("company"));
        exp.setRole((String) input.get("role"));
        exp.setDescription((String) input.get("description"));
        exp.setStartDate((String) input.get("startDate"));
        exp.setEndDate((String) input.get("endDate"));
        exp.setCurrent(Boolean.TRUE.equals(input.get("current")));
        return taService.addExperience(idNumber, exp);
    }

    @MutationMapping
    public Project addProject(@Argument String idNumber, @Argument Map<String, Object> input) {
        Project project = new Project();
        project.setTitle((String) input.get("title"));
        project.setDescription((String) input.get("description"));
        project.setTechStack((List<String>) input.getOrDefault("techStack", List.of()));
        project.setProjectUrl((String) input.get("projectUrl"));
        project.setGithubUrl((String) input.get("githubUrl"));
        return taService.addProject(idNumber, project);
    }

    @MutationMapping
    public SocialProfile saveSocialProfile(@Argument String idNumber, @Argument Map<String, String> input) {
        SocialProfile profile = new SocialProfile();
        profile.setGithub(input.get("github"));
        profile.setLinkedin(input.get("linkedin"));
        profile.setResumeUrl(input.get("resumeUrl"));
        profile.setTwitter(input.get("twitter"));
        profile.setKaggle(input.get("kaggle"));
        profile.setWebsite(input.get("website"));
        return taService.saveSocialProfile(idNumber, profile);
    }
}
