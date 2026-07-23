package com.speakerAi.activity.mapper;

import com.speakerAi.activity.dto.ActivitySummaryResponse;
import com.speakerAi.activity.entity.LessonActivity;
import com.speakerAi.activity.validation.ActivityContentValidator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ActivityMapper {

    private final ActivityContentValidator contentValidator;

    public ActivitySummaryResponse toSummary(LessonActivity source) {
        return ActivitySummaryResponse.builder()
                .id(source.getId())
                .type(source.getActivityType())
                .title(source.getTitle())
                .instruction(source.getInstruction())
                .content(contentValidator.publicContent(source.getActivityType(), source.getContent()))
                .orderIndex(source.getOrderIndex())
                .required(source.isRequired())
                .passingScore(source.getPassingScore())
                .estimatedSeconds(source.getEstimatedSeconds())
                .build();
    }
}
