package com.speakerAi.course.dto;

import com.speakerAi.activity.dto.ActivitySummaryResponse;
import com.speakerAi.course.entity.CourseLevel;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Published course metadata and its ordered active curriculum")
public class CourseContentResponse {

    @Schema(format = "uuid", requiredMode = Schema.RequiredMode.REQUIRED)
    private UUID courseId;

    @Schema(example = "ENGLISH_COMMUNICATION_A1", requiredMode = Schema.RequiredMode.REQUIRED)
    private String courseCode;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private String courseName;

    @Schema(nullable = true)
    private String description;

    @Schema(allowableValues = {"BEGINNER", "INTERMEDIATE", "ADVANCED"}, requiredMode = Schema.RequiredMode.REQUIRED)
    private CourseLevel level;

    @Schema(example = "en", nullable = true)
    private String languageCode;

    @Schema(nullable = true)
    private String thumbnailUrl;

    @Schema(minimum = "0", requiredMode = Schema.RequiredMode.REQUIRED)
    private int estimatedMinutes;

    @Schema(type = "string", format = "date-time", nullable = true)
    private String publishedAt;

    @Schema(description = "Modules ordered by orderIndex", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<ModuleContent> modules;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Ordered active course module")
    public static class ModuleContent {

        @Schema(format = "uuid", requiredMode = Schema.RequiredMode.REQUIRED)
        private UUID id;

        @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
        private String code;

        @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
        private String name;

        @Schema(nullable = true)
        private String description;

        @Schema(minimum = "0", requiredMode = Schema.RequiredMode.REQUIRED)
        private int orderIndex;

        @Schema(minimum = "0", requiredMode = Schema.RequiredMode.REQUIRED)
        private int estimatedMinutes;

        @Schema(description = "Lessons ordered by orderIndex", requiredMode = Schema.RequiredMode.REQUIRED)
        private List<LessonContent> lessons;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Ordered active lesson summary")
    public static class LessonContent {

        @Schema(format = "uuid", requiredMode = Schema.RequiredMode.REQUIRED)
        private UUID id;

        @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
        private String code;

        @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
        private String name;

        @Schema(nullable = true)
        private String description;

        @Schema(description = "Legacy lesson classification", allowableValues = {"THEORY", "PRACTICE", "SPEAKING", "MIXED"}, requiredMode = Schema.RequiredMode.REQUIRED)
        private String lessonType;

        @Schema(minimum = "0", requiredMode = Schema.RequiredMode.REQUIRED)
        private int orderIndex;

        @Schema(description = "Optional passing score from 0 to 100", minimum = "0", maximum = "100", nullable = true)
        private BigDecimal passingScore;

        @Schema(minimum = "0", requiredMode = Schema.RequiredMode.REQUIRED)
        private int estimatedMinutes;

        @Schema(description = "True when the lesson may be opened. This foundation exposes all active published-course lessons as available.", requiredMode = Schema.RequiredMode.REQUIRED)
        private boolean available;

        @Schema(description = "Activities ordered by orderIndex", requiredMode = Schema.RequiredMode.REQUIRED)
        private List<ActivitySummaryResponse> activities;
    }
}
