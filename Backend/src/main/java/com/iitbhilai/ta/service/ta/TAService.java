package com.iitbhilai.ta.service.ta;

import com.iitbhilai.ta.domain.ta.*;
import com.iitbhilai.ta.exception.ResourceNotFoundException;
import com.iitbhilai.ta.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class TAService {

    private final TARepository taRepository;
    private final EducationRepository educationRepository;
    private final SkillRepository skillRepository;
    private final ExperienceRepository experienceRepository;
    private final ProjectRepository projectRepository;
    private final SocialProfileRepository socialProfileRepository;

    @Cacheable(value = "taProfiles", key = "#idNumber")
    public TA findByIdNumber(String idNumber) {
        return taRepository.findByIdNumber(idNumber.toLowerCase())
                .orElseThrow(() -> new ResourceNotFoundException("TA not found: " + idNumber));
    }

    public List<TA> findAll() {
        return taRepository.findAll();
    }

    @CacheEvict(value = "taProfiles", key = "#idNumber")
    public TA updateTA(String idNumber, String name, String gender, String bio, String phoneNumber) {
        TA ta = findByIdNumber(idNumber);
        if (name != null) ta.setName(name.toLowerCase());
        if (gender != null) ta.setGender(gender.toLowerCase());
        if (bio != null) ta.setBio(bio.toLowerCase());
        if (phoneNumber != null) ta.setPhoneNumber(phoneNumber);
        ta.setUpdatedAt(Instant.now());
        return taRepository.save(ta);
    }

    @CacheEvict(value = "taProfiles", key = "#idNumber")
    public void deleteTA(String idNumber) {
        TA ta = findByIdNumber(idNumber);
        taRepository.delete(ta);
        // Cascade delete all profile data
        educationRepository.deleteByTaIdNumber(idNumber);
        skillRepository.deleteByTaIdNumber(idNumber);
        experienceRepository.deleteByTaIdNumber(idNumber);
        projectRepository.deleteByTaIdNumber(idNumber);
        socialProfileRepository.deleteByTaIdNumber(idNumber);
        log.info("Deleted TA and all profile data: {}", idNumber);
    }

    // Education
    public Education addEducation(String taIdNumber, Education education) {
        findByIdNumber(taIdNumber); // validate TA exists
        education.setTaIdNumber(taIdNumber.toLowerCase());
        return educationRepository.save(education);
    }

    public List<Education> getEducation(String taIdNumber) {
        return educationRepository.findByTaIdNumber(taIdNumber.toLowerCase());
    }

    // Skills
    public Skill saveSkills(String taIdNumber, Skill skill) {
        findByIdNumber(taIdNumber);
        skill.setTaIdNumber(taIdNumber.toLowerCase());
        // Upsert: delete existing and save new
        skillRepository.deleteByTaIdNumber(taIdNumber.toLowerCase());
        return skillRepository.save(skill);
    }

    public Skill getSkills(String taIdNumber) {
        return skillRepository.findByTaIdNumber(taIdNumber.toLowerCase())
                .orElseThrow(() -> new ResourceNotFoundException("Skills not found for TA: " + taIdNumber));
    }

    // Experience
    public Experience addExperience(String taIdNumber, Experience experience) {
        findByIdNumber(taIdNumber);
        experience.setTaIdNumber(taIdNumber.toLowerCase());
        return experienceRepository.save(experience);
    }

    public List<Experience> getExperience(String taIdNumber) {
        return experienceRepository.findByTaIdNumber(taIdNumber.toLowerCase());
    }

    // Projects
    public Project addProject(String taIdNumber, Project project) {
        findByIdNumber(taIdNumber);
        project.setTaIdNumber(taIdNumber.toLowerCase());
        return projectRepository.save(project);
    }

    public List<Project> getProjects(String taIdNumber) {
        return projectRepository.findByTaIdNumber(taIdNumber.toLowerCase());
    }

    // Social Profile
    public SocialProfile saveSocialProfile(String taIdNumber, SocialProfile profile) {
        findByIdNumber(taIdNumber);
        profile.setTaIdNumber(taIdNumber.toLowerCase());
        socialProfileRepository.deleteByTaIdNumber(taIdNumber.toLowerCase());
        return socialProfileRepository.save(profile);
    }

    public SocialProfile getSocialProfile(String taIdNumber) {
        return socialProfileRepository.findByTaIdNumber(taIdNumber.toLowerCase())
                .orElseThrow(() -> new ResourceNotFoundException("Social profile not found for TA: " + taIdNumber));
    }

    public List<String> getTACourses(String taIdNumber) {
        return findByIdNumber(taIdNumber).getApproved();
    }
}
