package com.speakerAi.activity.model.internal;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InternalSpeakingContent {
    private String referenceText;
    private String audioUrl;
    private List<String> evaluationCriteria;
}
