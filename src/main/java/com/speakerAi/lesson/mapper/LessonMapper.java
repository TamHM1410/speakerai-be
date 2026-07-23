package com.speakerAi.lesson.mapper;

import com.speakerAi.activity.dto.ActivitySummaryResponse;
import com.speakerAi.lesson.dto.LessonDetailResponse;
import com.speakerAi.lesson.entity.Lesson;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class LessonMapper {

    public LessonDetailResponse toDetail(Lesson source, List<ActivitySummaryResponse> activities) {
        return LessonDetailResponse.builder()
                .id(source.getId())
                .moduleId(source.getModuleId())
                .code(source.getCode())
                .name(source.getName())
                .description(source.getDescription())
                .lessonType(source.getLessonType())
                .orderIndex(source.getOrderIndex())
                .passingScore(source.getPassingScore())
                .estimatedMinutes(source.getEstimatedMinutes())
                .available(true)
                .activities(activities)
                .build();
    }
}
