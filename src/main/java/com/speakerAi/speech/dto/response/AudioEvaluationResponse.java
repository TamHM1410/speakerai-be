package com.speakerAi.speech.dto.response;

public record AudioEvaluationResponse(
        String transcript,
        String evaluationEnglish,
        String evaluationVietnamese,
        String topic,
        WhisperTranscriptResponse whisper,
        OllamaEvaluationResponse ollama
) {
}
