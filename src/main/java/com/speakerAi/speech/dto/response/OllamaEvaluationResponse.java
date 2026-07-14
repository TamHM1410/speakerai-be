package com.speakerAi.speech.dto.response;

public record OllamaEvaluationResponse(
        String evaluationEnglish,
        String evaluationVietnamese,
        Object raw
) {
}
