package com.speakerAi.activity.dto.publiccontent;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(name = "TheoryActivityContent", description = "Safe public theory reading content")
public class TheoryActivityContentResponse implements PublicActivityContent {

    @Schema(description = "Theory text or markdown", example = "Hello is a common greeting.", requiredMode = Schema.RequiredMode.REQUIRED)
    private String body;
}
