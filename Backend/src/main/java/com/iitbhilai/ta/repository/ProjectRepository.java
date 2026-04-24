package com.iitbhilai.ta.repository;

import com.iitbhilai.ta.domain.ta.Project;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProjectRepository extends MongoRepository<Project, String> {
    List<Project> findByTaIdNumber(String taIdNumber);
    void deleteByTaIdNumber(String taIdNumber);
}
