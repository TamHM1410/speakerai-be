package com.speakerAi.speech.dto.response;

public record WhisperTranscriptResponse(
        String transcript,
        Object raw
) {
}
