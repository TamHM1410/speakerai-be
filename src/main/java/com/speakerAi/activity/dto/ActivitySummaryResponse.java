package com.speakerAi.activity.dto;

import com.speakerAi.activity.dto.publiccontent.PublicActivityContent;
import com.speakerAi.activity.entity.ActivityType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Ordered public lesson activity summary and safe content")
public class ActivitySummaryResponse {

    @Schema(format = "uuid", requiredMode = Schema.RequiredMode.REQUIRED)
    private UUID id;

    @Schema(description = "Supported activity type", allowableValues = {"THEORY", "MULTIPLE_CHOICE", "SPEAKING"}, requiredMode = Schema.RequiredMode.REQUIRED)
    private ActivityType type;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private String title;

    @Schema(description = "Optional learner instruction", nullable = true)
    private String instruction;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private PublicActivityContent content;

    @Schema(minimum = "0", requiredMode = Schema.RequiredMode.REQUIRED)
    private int orderIndex;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private boolean required;

    @Schema(description = "Optional passing score from 0 to 100", minimum = "0", maximum = "100", nullable = true)
    private BigDecimal passingScore;

    @Schema(minimum = "0", requiredMode = Schema.RequiredMode.REQUIRED)
    private int estimatedSeconds;
}
