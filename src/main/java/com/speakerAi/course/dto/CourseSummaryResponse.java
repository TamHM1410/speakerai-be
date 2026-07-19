package com.speakerAi.course.dto;

import com.speakerAi.course.entity.CourseLevel;
import lombok.*;
import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class CourseSummaryResponse {
    private UUID id;
    private String code;
    private String name;
    private String description;
    private CourseLevel level;
    private String languageCode;
    private int estimatedMinutes;
}
