package com.speakerAi.translate.dto.request;

import jakarta.validation.constraints.NotBlank;

public record TranslateRequest(
        @NotBlank(message = "Text is required")
        String text,

        @NotBlank(message = "Source language is required")
        String source,

        @NotBlank(message = "Target language is required")
        String target
) {
}
