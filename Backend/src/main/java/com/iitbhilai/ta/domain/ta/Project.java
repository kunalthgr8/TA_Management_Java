package com.iitbhilai.ta.domain.ta;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.List;

@Document(collection = "ta_projects")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Project {

    @Id
    private String id;

    @Indexed
    private String taIdNumber;

    private String title;
    private String description;
    private List<String> techStack;
    private String projectUrl;
    private String githubUrl;
}
