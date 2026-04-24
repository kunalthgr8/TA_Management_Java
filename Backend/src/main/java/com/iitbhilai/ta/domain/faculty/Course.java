package com.iitbhilai.ta.domain.faculty;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.ArrayList;
import java.util.List;

@Document(collection = "courses")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@CompoundIndex(name = "faculty_course_idx", def = "{'facultyIdNumber': 1, 'courseCode': 1}", unique = true)
public class Course {

    @Id
    private String id;

    @Indexed
    private String facultyIdNumber;

    private String courseName;

    @Indexed
    private String courseCode;

    private String semester;

    @Builder.Default
    private List<String> skills = new ArrayList<>();

    @Builder.Default
    private List<String> selectedTAs = new ArrayList<>();

    @Builder.Default
    private CourseStatus status = CourseStatus.PRE_COURSE_REGISTER;
}
