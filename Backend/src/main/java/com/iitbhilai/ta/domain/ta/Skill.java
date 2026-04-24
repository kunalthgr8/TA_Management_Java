package com.iitbhilai.ta.domain.ta;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.List;

@Document(collection = "ta_skills")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Skill {

    @Id
    private String id;

    @Indexed
    private String taIdNumber;

    private List<String> primarySkills;
    private List<String> secondarySkills;
    private String areaOfSpecialization;
}
