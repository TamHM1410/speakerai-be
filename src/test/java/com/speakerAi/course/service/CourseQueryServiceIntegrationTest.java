package com.speakerAi.course.service;

import com.speakerAi.activity.entity.*;
import com.speakerAi.activity.repository.LessonActivityRepository;
import com.speakerAi.activity.mapper.ActivityMapper;
import com.speakerAi.activity.validation.ActivityContentValidator;
import com.speakerAi.activity.dto.publiccontent.MultipleChoiceActivityContentResponse;
import com.speakerAi.course.dto.CourseContentResponse;
import com.speakerAi.course.entity.*;
import com.speakerAi.course.repository.*;
import com.speakerAi.course.mapper.CourseMapper;
import com.speakerAi.lesson.entity.Lesson;
import com.speakerAi.lesson.repository.LessonRepository;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@SpringJUnitConfig(classes={CourseQueryService.class,CourseMapper.class,ActivityMapper.class,ActivityContentValidator.class})
class CourseQueryServiceIntegrationTest {
    @MockitoBean CourseRepository courses; @MockitoBean CourseModuleRepository modules;
    @MockitoBean LessonRepository lessons; @MockitoBean LessonActivityRepository activities;
    @jakarta.annotation.Resource CourseQueryService service;

    @Test void buildsOrderedContentAndHidesCorrectAnswer() {
        UUID courseId=UUID.randomUUID(),moduleId=UUID.randomUUID(),secondModuleId=UUID.randomUUID();
        UUID lessonId=UUID.randomUUID(),secondLessonId=UUID.randomUUID(),thirdLessonId=UUID.randomUUID();
        var course=new Course();course.setId(courseId);course.setCode("ENGLISH_A1");course.setName("English A1");course.setLevel(CourseLevel.BEGINNER);course.setStatus(CourseStatus.PUBLISHED);
        var module=new CourseModule();module.setId(moduleId);module.setCode("M1");module.setName("Greetings");module.setOrderIndex(1);
        var secondModule=new CourseModule();secondModule.setId(secondModuleId);secondModule.setCode("M2");secondModule.setName("Introductions");secondModule.setOrderIndex(2);
        var lesson=new Lesson();lesson.setId(lessonId);lesson.setModuleId(moduleId);lesson.setCode("L1");lesson.setName("Hello");lesson.setLessonType("MIXED");lesson.setOrderIndex(1);
        var secondLesson=new Lesson();secondLesson.setId(secondLessonId);secondLesson.setModuleId(moduleId);secondLesson.setCode("L2");secondLesson.setName("Meet");secondLesson.setLessonType("MIXED");secondLesson.setOrderIndex(2);
        var thirdLesson=new Lesson();thirdLesson.setId(thirdLessonId);thirdLesson.setModuleId(secondModuleId);thirdLesson.setCode("L3");thirdLesson.setName("Review");thirdLesson.setLessonType("MIXED");thirdLesson.setOrderIndex(1);
        var theory=new LessonActivity();theory.setId(UUID.randomUUID());theory.setLessonId(lessonId);theory.setActivityType(ActivityType.THEORY);theory.setTitle("Read");theory.setContent("{\"body\":\"Hello\"}");theory.setOrderIndex(1);
        var activity=new LessonActivity();activity.setId(UUID.randomUUID());activity.setLessonId(lessonId);activity.setActivityType(ActivityType.MULTIPLE_CHOICE);activity.setTitle("Choose");activity.setContent("{\"question\":\"Q\",\"options\":[\"A\"],\"correctAnswer\":\"A\"}");activity.setOrderIndex(2);
        when(courses.findByIdAndStatus(courseId,CourseStatus.PUBLISHED)).thenReturn(Optional.of(course));
        when(modules.findByCourseIdAndActiveTrueOrderByOrderIndexAsc(courseId)).thenReturn(List.of(module,secondModule));
        when(lessons.findByModuleIdInAndActiveTrueOrderByModuleIdAscOrderIndexAsc(List.of(moduleId,secondModuleId))).thenReturn(List.of(lesson,secondLesson,thirdLesson));
        when(activities.findByLessonIdInAndActiveTrueOrderByLessonIdAscOrderIndexAsc(List.of(lessonId,secondLessonId,thirdLessonId))).thenReturn(List.of(theory,activity));

        var response=service.content(courseId);
        var activityResponse=response.getModules().getFirst().getLessons().getFirst().getActivities().get(1);
        var visible=(MultipleChoiceActivityContentResponse) activityResponse.getContent();
        assertEquals("Q",visible.getQuestion());
        assertEquals("A",visible.getOptions().getFirst().getId());
        assertEquals("A",visible.getOptions().getFirst().getText());
        assertTrue(response.getModules().getFirst().getLessons().getFirst().isAvailable());
        assertEquals("ENGLISH_A1", response.getCourseCode());
        assertEquals(List.of("M1","M2"),response.getModules().stream().map(CourseContentResponse.ModuleContent::getCode).toList());
        assertEquals(List.of("L1","L2"),response.getModules().getFirst().getLessons().stream().map(CourseContentResponse.LessonContent::getCode).toList());
        assertEquals(List.of(1,2),response.getModules().getFirst().getLessons().getFirst().getActivities().stream().map(com.speakerAi.activity.dto.ActivitySummaryResponse::getOrderIndex).toList());
        verify(lessons).findByModuleIdInAndActiveTrueOrderByModuleIdAscOrderIndexAsc(List.of(moduleId,secondModuleId));
        verify(activities).findByLessonIdInAndActiveTrueOrderByLessonIdAscOrderIndexAsc(List.of(lessonId,secondLessonId,thirdLessonId));
    }

    @Test void returnsNotFoundForAnUnpublishedOrMissingCourse() {
        UUID courseId=UUID.randomUUID();
        when(courses.findByIdAndStatus(courseId,CourseStatus.PUBLISHED)).thenReturn(Optional.empty());

        var exception=assertThrows(org.springframework.web.server.ResponseStatusException.class,()->service.findOne(courseId));

        assertEquals(404,exception.getStatusCode().value());
    }
}
