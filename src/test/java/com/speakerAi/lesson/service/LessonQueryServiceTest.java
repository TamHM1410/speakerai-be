package com.speakerAi.lesson.service;

import com.google.gson.Gson;
import com.speakerAi.activity.dto.publiccontent.MultipleChoiceActivityContentResponse;
import com.speakerAi.activity.entity.ActivityType;
import com.speakerAi.activity.entity.LessonActivity;
import com.speakerAi.activity.mapper.ActivityMapper;
import com.speakerAi.activity.repository.LessonActivityRepository;
import com.speakerAi.activity.validation.ActivityContentValidator;
import com.speakerAi.lesson.entity.Lesson;
import com.speakerAi.lesson.mapper.LessonMapper;
import com.speakerAi.lesson.repository.LessonRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LessonQueryServiceTest {

    @Mock LessonRepository lessonRepository;
    @Mock LessonActivityRepository activityRepository;

    private LessonQueryService service;

    @BeforeEach
    void setUp() {
        ActivityMapper activityMapper = new ActivityMapper(new ActivityContentValidator());
        service = new LessonQueryService(lessonRepository, activityRepository, new LessonMapper(), activityMapper);
    }

    @Test void returnsOrderedSafeActivityContent() {
        UUID lessonId = UUID.randomUUID();
        Lesson lesson = new Lesson();
        lesson.setId(lessonId);
        lesson.setModuleId(UUID.randomUUID());
        lesson.setCode("GREETING_PEOPLE");
        lesson.setName("Greeting People");
        lesson.setLessonType("MIXED");
        lesson.setOrderIndex(1);
        lesson.setActive(true);

        LessonActivity activity = new LessonActivity();
        activity.setId(UUID.randomUUID());
        activity.setLessonId(lessonId);
        activity.setActivityType(ActivityType.MULTIPLE_CHOICE);
        activity.setTitle("Choose the greeting");
        activity.setContent("{\"question\":\"Which sentence is a greeting?\",\"options\":[{\"id\":\"A\",\"text\":\"Hello!\",\"correct\":true}],\"correctOptionId\":\"A\",\"modelInstructions\":\"secret\"}");
        activity.setOrderIndex(2);
        activity.setActive(true);

        when(lessonRepository.findByIdAndActiveTrue(lessonId)).thenReturn(Optional.of(lesson));
        when(activityRepository.findByLessonIdAndActiveTrueOrderByOrderIndexAsc(lessonId)).thenReturn(List.of(activity));

        var response = service.findOne(lessonId);
        var content = (MultipleChoiceActivityContentResponse) response.getActivities().getFirst().getContent();

        assertTrue(response.isAvailable());
        assertEquals(2, response.getActivities().getFirst().getOrderIndex());
        assertEquals("A", content.getOptions().getFirst().getId());
        String publicJson = new Gson().toJson(content);
        assertFalse(publicJson.contains("correct"));
        assertFalse(publicJson.contains("modelInstructions"));
    }

    @Test void returnsNotFoundForMissingOrInactiveLesson() {
        UUID lessonId = UUID.randomUUID();
        when(lessonRepository.findByIdAndActiveTrue(lessonId)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () -> service.findOne(lessonId));

        assertEquals(404, exception.getStatusCode().value());
    }
}
