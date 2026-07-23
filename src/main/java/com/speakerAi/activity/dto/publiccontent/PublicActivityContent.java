package com.speakerAi.activity.dto.publiccontent;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(
        description = "Public activity content. Correct answers, evaluator configuration and model-only instructions are never included.",
        oneOf = {
                TheoryActivityContentResponse.class,
                MultipleChoiceActivityContentResponse.class,
                SpeakingActivityContentResponse.class
        }
)
public interface PublicActivityContent {
}
