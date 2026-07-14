package com.speakerAi.translate.dto.response;

public record TranslateResponse(
        String translatedText,
        String source,
        String target
) {
}
