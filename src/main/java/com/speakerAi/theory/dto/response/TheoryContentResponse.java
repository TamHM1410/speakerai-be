package com.speakerAi.theory.dto.response;

import com.fasterxml.jackson.databind.JsonNode;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class TheoryContentResponse {
    String type;
    String content;
    JsonNode extraData;
}
