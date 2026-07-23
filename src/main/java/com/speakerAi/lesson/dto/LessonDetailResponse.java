package com.speakerAi.lesson.dto;

import com.speakerAi.activity.dto.ActivitySummaryResponse;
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
@Schema(description = "Active lesson detail with ordered safe public activities")
public class LessonDetailResponse {

    @Schema(format = "uuid", requiredMode = Schema.RequiredMode.REQUIRED)
    private UUID id;

    @Schema(description = "Owning course-module identifier", format = "uuid", requiredMode = Schema.RequiredMode.REQUIRED)
    private UUID moduleId;

    @Schema(example = "GREETING_PEOPLE", requiredMode = Schema.RequiredMode.REQUIRED)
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

    @Schema(description = "True because only an active lesson is returned in this foundation", requiredMode = Schema.RequiredMode.REQUIRED)
    private boolean available;

    @Schema(description = "Activities ordered by orderIndex", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<ActivitySummaryResponse> activities;
}
