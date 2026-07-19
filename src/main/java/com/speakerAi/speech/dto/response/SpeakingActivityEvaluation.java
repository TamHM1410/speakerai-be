package com.speakerAi.speech.dto.response;
import lombok.*;
import java.math.BigDecimal;
import java.util.Map;
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class SpeakingActivityEvaluation { private String transcript; private BigDecimal score; private String feedbackEnglish; private String feedbackVietnamese; private Map<String,BigDecimal> criteriaScores; }
