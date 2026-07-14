package com.speakerAi.theory.dto.response;

import lombok.Builder;
import lombok.Value;

import java.util.UUID;

@Value
@Builder
public class TheoryTopicResponse {
    UUID id;
    String title;
    String category;
}
