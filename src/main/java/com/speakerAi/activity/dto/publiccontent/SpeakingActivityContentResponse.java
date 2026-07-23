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
@Schema(name = "SpeakingActivityContent", description = "Safe learner-visible speaking prompt")
public class SpeakingActivityContentResponse implements PublicActivityContent {

    @Schema(description = "Text the learner should say", example = "Hello! Nice to meet you.", requiredMode = Schema.RequiredMode.REQUIRED)
    private String referenceText;

    @Schema(description = "Optional reference-audio URL", nullable = true)
    private String audioUrl;
}
