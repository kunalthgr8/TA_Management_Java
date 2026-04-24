package com.iitbhilai.ta.domain.ta;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "ta_social_profiles")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SocialProfile {

    @Id
    private String id;

    @Indexed(unique = true)
    private String taIdNumber;

    private String github;
    private String linkedin;
    private String resumeUrl;
    private String twitter;
    private String kaggle;
    private String website;
}
