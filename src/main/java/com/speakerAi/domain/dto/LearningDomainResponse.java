package com.speakerAi.domain.dto;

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
@Schema(description = "Top-level active learning domain")
public class LearningDomainResponse {

    @Schema(description = "Stable domain identifier", format = "uuid", requiredMode = Schema.RequiredMode.REQUIRED)
    private UUID id;

    @Schema(description = "Stable domain code", example = "LANGUAGE", requiredMode = Schema.RequiredMode.REQUIRED)
    private String code;

    @Schema(description = "Display name", example = "Languages", requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;

    @Schema(description = "Optional domain description", nullable = true)
    private String description;

    @Schema(description = "Optional icon URL", nullable = true)
    private String iconUrl;

    @Schema(description = "Zero-based or positive catalog ordering value", minimum = "0", requiredMode = Schema.RequiredMode.REQUIRED)
    private int orderIndex;
}
