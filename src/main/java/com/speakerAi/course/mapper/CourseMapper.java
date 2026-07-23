package com.speakerAi.course.mapper;

import com.speakerAi.activity.dto.ActivitySummaryResponse;
import com.speakerAi.activity.entity.LessonActivity;
import com.speakerAi.activity.mapper.ActivityMapper;
import com.speakerAi.course.dto.*;
import com.speakerAi.course.dto.CourseContentResponse.*;
import com.speakerAi.course.entity.*;
import com.speakerAi.lesson.entity.Lesson;
import org.springframework.stereotype.Component;
import java.util.List;

@Component
public class CourseMapper {
    private final ActivityMapper activityMapper;
    public CourseMapper(ActivityMapper activityMapper){this.activityMapper=activityMapper;}

    public CourseSummaryResponse toSummary(Course source){return CourseSummaryResponse.builder()
            .id(source.getId()).categoryId(source.getCategoryId()).code(source.getCode()).name(source.getName())
            .description(source.getDescription()).level(source.getLevel()).languageCode(source.getLanguageCode())
            .thumbnailUrl(source.getThumbnailUrl()).estimatedMinutes(source.getEstimatedMinutes()).status(source.getStatus())
            .publishedAt(source.getPublishedAt() == null ? null : source.getPublishedAt().toString()).build();}

    public CourseContentResponse toContent(Course source,List<ModuleContent> modules){return CourseContentResponse.builder()
            .courseId(source.getId()).courseCode(source.getCode()).courseName(source.getName()).description(source.getDescription())
            .level(source.getLevel()).languageCode(source.getLanguageCode()).thumbnailUrl(source.getThumbnailUrl())
            .estimatedMinutes(source.getEstimatedMinutes())
            .publishedAt(source.getPublishedAt() == null ? null : source.getPublishedAt().toString()).modules(modules).build();}

    public ModuleContent toModule(CourseModule source,List<LessonContent> lessons){return ModuleContent.builder()
            .id(source.getId()).code(source.getCode()).name(source.getName()).description(source.getDescription())
            .orderIndex(source.getOrderIndex()).estimatedMinutes(source.getEstimatedMinutes()).lessons(lessons).build();}

    public LessonContent toLesson(Lesson source,List<ActivitySummaryResponse> activities){return LessonContent.builder()
            .id(source.getId()).code(source.getCode()).name(source.getName()).description(source.getDescription())
            .lessonType(source.getLessonType()).orderIndex(source.getOrderIndex()).passingScore(source.getPassingScore())
            .estimatedMinutes(source.getEstimatedMinutes()).available(true).activities(activities).build();}

    public ActivitySummaryResponse toActivity(LessonActivity source){return activityMapper.toSummary(source);}
}
