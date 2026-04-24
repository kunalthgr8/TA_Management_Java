package com.iitbhilai.ta.domain.ta;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "ta_experience")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Experience {

    @Id
    private String id;

    @Indexed
    private String taIdNumber;

    private String company;
    private String role;
    private String description;
    private String startDate;
    private String endDate;
    private boolean current;
}
