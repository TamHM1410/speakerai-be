package com.speakerAi.activity.dto.publiccontent;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(name = "MultipleChoiceActivityContent", description = "Safe public multiple-choice content without an answer key")
public class MultipleChoiceActivityContentResponse implements PublicActivityContent {

    @Schema(description = "Question shown to the learner", example = "Which sentence is a greeting?", requiredMode = Schema.RequiredMode.REQUIRED)
    private String question;

    @ArraySchema(
            minItems = 1,
            schema = @Schema(implementation = MultipleChoiceOptionResponse.class),
            arraySchema = @Schema(description = "Ordered learner-visible options", requiredMode = Schema.RequiredMode.REQUIRED)
    )
    private List<MultipleChoiceOptionResponse> options;
}
