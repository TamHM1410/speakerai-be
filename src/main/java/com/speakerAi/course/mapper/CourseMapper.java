package com.speakerAi.course.mapper;

import com.speakerAi.activity.entity.LessonActivity;
import com.speakerAi.activity.validation.ActivityContentValidator;
import com.speakerAi.course.dto.*;
import com.speakerAi.course.dto.CourseContentResponse.*;
import com.speakerAi.course.entity.*;
import com.speakerAi.lesson.entity.Lesson;
import org.springframework.stereotype.Component;
import java.util.List;

@Component
public class CourseMapper {
    private final ActivityContentValidator validator;
    public CourseMapper(ActivityContentValidator validator){this.validator=validator;}

    public CourseSummaryResponse toSummary(Course source){return CourseSummaryResponse.builder()
            .id(source.getId()).code(source.getCode()).name(source.getName()).description(source.getDescription())
            .level(source.getLevel()).languageCode(source.getLanguageCode()).estimatedMinutes(source.getEstimatedMinutes()).build();}

    public CourseContentResponse toContent(Course source,List<ModuleContent> modules){return CourseContentResponse.builder()
            .courseId(source.getId()).courseName(source.getName()).modules(modules).build();}

    public ModuleContent toModule(CourseModule source,List<LessonContent> lessons){return ModuleContent.builder()
            .id(source.getId()).code(source.getCode()).name(source.getName()).orderIndex(source.getOrderIndex()).lessons(lessons).build();}

    public LessonContent toLesson(Lesson source,List<ActivityContent> activities){return LessonContent.builder()
            .id(source.getId()).code(source.getCode()).name(source.getName()).lessonType(source.getLessonType())
            .orderIndex(source.getOrderIndex()).passingScore(source.getPassingScore()).activities(activities).build();}

    public ActivityContent toActivity(LessonActivity source){return ActivityContent.builder()
            .id(source.getId()).type(source.getActivityType()).title(source.getTitle()).instruction(source.getInstruction())
            .content(validator.publicContent(source.getActivityType(),source.getContent())).orderIndex(source.getOrderIndex())
            .required(source.isRequired()).passingScore(source.getPassingScore()).estimatedSeconds(source.getEstimatedSeconds()).build();}
}
