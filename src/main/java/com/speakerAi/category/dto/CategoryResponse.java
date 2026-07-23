package com.speakerAi.category.dto;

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
@Schema(description = "Active learning category in a domain")
public class CategoryResponse {

    @Schema(description = "Stable category identifier", format = "uuid", requiredMode = Schema.RequiredMode.REQUIRED)
    private UUID id;

    @Schema(description = "Owning learning-domain identifier", format = "uuid", requiredMode = Schema.RequiredMode.REQUIRED)
    private UUID domainId;

    @Schema(description = "Optional parent category identifier", format = "uuid", nullable = true)
    private UUID parentId;

    @Schema(description = "Stable category code", example = "ENGLISH", requiredMode = Schema.RequiredMode.REQUIRED)
    private String code;

    @Schema(description = "Display name", example = "English", requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;

    @Schema(description = "Optional category description", nullable = true)
    private String description;

    @Schema(description = "Zero-based or positive ordering value", minimum = "0", requiredMode = Schema.RequiredMode.REQUIRED)
    private int orderIndex;
}
