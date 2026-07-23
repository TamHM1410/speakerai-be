package com.speakerAi.lesson.controller;

import com.speakerAi.activity.dto.ActivitySummaryResponse;
import com.speakerAi.activity.dto.publiccontent.SpeakingActivityContentResponse;
import com.speakerAi.activity.entity.ActivityType;
import com.speakerAi.lesson.dto.LessonDetailResponse;
import com.speakerAi.lesson.service.LessonQueryService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.when;
import static org.springframework.http.HttpStatus.NOT_FOUND;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(LessonController.class)
@AutoConfigureMockMvc(addFilters = false)
class LessonControllerTest {

    @Autowired MockMvc mvc;
    @MockitoBean LessonQueryService service;

    @Test void returnsLessonAndSafeSpeakingContent() throws Exception {
        UUID lessonId = UUID.randomUUID();
        var activity = ActivitySummaryResponse.builder()
                .id(UUID.randomUUID())
                .type(ActivityType.SPEAKING)
                .title("Greet someone")
                .content(SpeakingActivityContentResponse.builder()
                        .referenceText("Hello! Nice to meet you.")
                        .audioUrl("/audio/greeting.mp3")
                        .build())
                .orderIndex(3)
                .required(true)
                .estimatedSeconds(180)
                .build();
        when(service.findOne(lessonId)).thenReturn(LessonDetailResponse.builder()
                .id(lessonId)
                .moduleId(UUID.randomUUID())
                .code("GREETING_PEOPLE")
                .name("Greeting People")
                .lessonType("MIXED")
                .orderIndex(1)
                .available(true)
                .activities(List.of(activity))
                .build());

        mvc.perform(get("/api/v1/lessons/{lessonId}", lessonId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(lessonId.toString()))
                .andExpect(jsonPath("$.available").value(true))
                .andExpect(jsonPath("$.activities[0].type").value("SPEAKING"))
                .andExpect(jsonPath("$.activities[0].content.referenceText").value("Hello! Nice to meet you."))
                .andExpect(jsonPath("$.activities[0].content.evaluationCriteria").doesNotExist())
                .andExpect(jsonPath("$.activities[0].content.modelInstructions").doesNotExist());
    }

    @Test void returnsNotFoundAndValidatesLessonId() throws Exception {
        UUID lessonId = UUID.randomUUID();
        when(service.findOne(lessonId)).thenThrow(new ResponseStatusException(NOT_FOUND, "Lesson not found"));

        mvc.perform(get("/api/v1/lessons/{lessonId}", lessonId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Lesson not found"));
        mvc.perform(get("/api/v1/lessons/not-a-uuid"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }
}
