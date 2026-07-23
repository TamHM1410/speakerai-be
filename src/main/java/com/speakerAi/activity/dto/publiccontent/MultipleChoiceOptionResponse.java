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
@Schema(description = "Public answer option without correctness metadata")
public class MultipleChoiceOptionResponse {

    @Schema(description = "Stable option identifier", example = "A", requiredMode = Schema.RequiredMode.REQUIRED)
    private String id;

    @Schema(description = "Learner-visible option text", example = "Hello!", requiredMode = Schema.RequiredMode.REQUIRED)
    private String text;
}
