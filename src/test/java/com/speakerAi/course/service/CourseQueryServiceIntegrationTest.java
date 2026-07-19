package com.speakerAi.course.service;

import com.google.gson.Gson;
import com.speakerAi.activity.entity.*;
import com.speakerAi.activity.repository.LessonActivityRepository;
import com.speakerAi.activity.validation.ActivityContentValidator;
import com.speakerAi.course.entity.*;
import com.speakerAi.course.repository.*;
import com.speakerAi.course.mapper.CourseMapper;
import com.speakerAi.lesson.entity.Lesson;
import com.speakerAi.lesson.repository.LessonRepository;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.*;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@SpringJUnitConfig(classes={CourseQueryService.class,CourseMapper.class,ActivityContentValidator.class,CourseQueryServiceIntegrationTest.Config.class})
class CourseQueryServiceIntegrationTest {
    @Configuration static class Config { @Bean Gson gson(){return new Gson();} }
    @MockitoBean CourseRepository courses; @MockitoBean CourseModuleRepository modules;
    @MockitoBean LessonRepository lessons; @MockitoBean LessonActivityRepository activities;
    @jakarta.annotation.Resource CourseQueryService service;

    @Test void buildsOrderedContentAndHidesCorrectAnswer() {
        UUID courseId=UUID.randomUUID(),moduleId=UUID.randomUUID(),lessonId=UUID.randomUUID();
        var course=new Course();course.setId(courseId);course.setCode("ENGLISH_A1");course.setName("English A1");course.setLevel(CourseLevel.BEGINNER);course.setStatus(CourseStatus.PUBLISHED);
        var module=new CourseModule();module.setId(moduleId);module.setCode("M1");module.setName("Greetings");module.setOrderIndex(1);
        var lesson=new Lesson();lesson.setId(lessonId);lesson.setCode("L1");lesson.setName("Hello");lesson.setLessonType("MIXED");lesson.setOrderIndex(1);
        var activity=new LessonActivity();activity.setId(UUID.randomUUID());activity.setActivityType(ActivityType.MULTIPLE_CHOICE);activity.setTitle("Choose");activity.setContent("{\"question\":\"Q\",\"options\":[\"A\"],\"correctAnswer\":\"A\"}");activity.setOrderIndex(1);
        when(courses.findByIdAndStatus(courseId,CourseStatus.PUBLISHED)).thenReturn(Optional.of(course));
        when(modules.findByCourseIdAndActiveTrueOrderByOrderIndexAsc(courseId)).thenReturn(List.of(module));
        when(lessons.findByModuleIdAndActiveTrueOrderByOrderIndexAsc(moduleId)).thenReturn(List.of(lesson));
        when(activities.findByLessonIdAndActiveTrueOrderByOrderIndexAsc(lessonId)).thenReturn(List.of(activity));

        var response=service.content(courseId);
        var visible=response.getModules().getFirst().getLessons().getFirst().getActivities().getFirst().getContent().getAsJsonObject();
        assertEquals("Q",visible.get("question").getAsString());assertFalse(visible.has("correctAnswer"));
    }
}
