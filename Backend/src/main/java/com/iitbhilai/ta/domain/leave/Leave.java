package com.iitbhilai.ta.domain.leave;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.time.LocalDate;

@Document(collection = "leaves")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Leave {

    @Id
    private String id;

    @Indexed
    private String taIdNumber;

    @Indexed
    private String courseCode;

    private String reason;
    private LocalDate startDate;
    private LocalDate endDate;

    @Builder.Default
    private LeaveStatus status = LeaveStatus.PENDING;

    private String reviewedBy;  // faculty idNumber who approved/rejected

    private Instant appliedAt;
    private Instant reviewedAt;
}
