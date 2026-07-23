package com.speakerAi.course.dto;

import com.speakerAi.course.entity.CourseLevel;
import com.speakerAi.course.entity.CourseStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Published course metadata")
public class CourseSummaryResponse {

    @Schema(format = "uuid", requiredMode = Schema.RequiredMode.REQUIRED)
    private UUID id;

    @Schema(description = "Owning category identifier", format = "uuid", requiredMode = Schema.RequiredMode.REQUIRED)
    private UUID categoryId;

    @Schema(example = "ENGLISH_COMMUNICATION_A1", requiredMode = Schema.RequiredMode.REQUIRED)
    private String code;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;

    @Schema(nullable = true)
    private String description;

    @Schema(allowableValues = {"BEGINNER", "INTERMEDIATE", "ADVANCED"}, requiredMode = Schema.RequiredMode.REQUIRED)
    private CourseLevel level;

    @Schema(description = "Optional BCP 47 language code", example = "en", nullable = true)
    private String languageCode;

    @Schema(description = "Optional course image URL", nullable = true)
    private String thumbnailUrl;

    @Schema(minimum = "0", requiredMode = Schema.RequiredMode.REQUIRED)
    private int estimatedMinutes;

    @Schema(allowableValues = {"DRAFT", "PUBLISHED", "ARCHIVED"}, requiredMode = Schema.RequiredMode.REQUIRED)
    private CourseStatus status;

    @Schema(description = "Publication time in ISO-8601 format", type = "string", format = "date-time", nullable = true)
    private String publishedAt;
}
