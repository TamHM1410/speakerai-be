package com.speakerAi.course.controller;

import com.speakerAi.activity.dto.ActivitySummaryResponse;
import com.speakerAi.activity.dto.publiccontent.MultipleChoiceActivityContentResponse;
import com.speakerAi.activity.dto.publiccontent.MultipleChoiceOptionResponse;
import com.speakerAi.activity.entity.ActivityType;
import com.speakerAi.course.dto.CourseSummaryResponse;
import com.speakerAi.course.dto.CourseContentResponse;
import com.speakerAi.course.entity.CourseLevel;
import com.speakerAi.course.service.CourseQueryService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;
import static org.springframework.http.HttpStatus.NOT_FOUND;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CourseController.class)
@AutoConfigureMockMvc(addFilters=false)
class CourseControllerIntegrationTest {
    @Autowired MockMvc mvc;
    @MockitoBean CourseQueryService service;

    @Test void listsCoursesAtVersionedEndpoint() throws Exception {
        UUID id=UUID.randomUUID();when(service.findAll()).thenReturn(List.of(CourseSummaryResponse.builder().id(id).code("ENGLISH_A1").name("English A1").description("Starter").level(CourseLevel.BEGINNER).languageCode("en").estimatedMinutes(60).build()));
        mvc.perform(get("/api/v1/courses")).andExpect(status().isOk()).andExpect(jsonPath("$[0].id").value(id.toString())).andExpect(jsonPath("$[0].code").value("ENGLISH_A1"));
    }

    @Test void getsCourseAndContentRoutes() throws Exception {
        UUID id=UUID.randomUUID();var summary=CourseSummaryResponse.builder().id(id).code("ENGLISH_A1").name("English A1").level(CourseLevel.BEGINNER).languageCode("en").estimatedMinutes(60).build();
        when(service.findOne(id)).thenReturn(summary);
        var publicContent=MultipleChoiceActivityContentResponse.builder()
                .question("Which sentence is a greeting?")
                .options(List.of(MultipleChoiceOptionResponse.builder().id("A").text("Hello!").build()))
                .build();
        var activity=ActivitySummaryResponse.builder().id(UUID.randomUUID()).type(ActivityType.MULTIPLE_CHOICE)
                .title("Choose").content(publicContent).orderIndex(1).required(true).estimatedSeconds(30).build();
        var lesson=CourseContentResponse.LessonContent.builder().id(UUID.randomUUID()).code("GREETING_PEOPLE")
                .name("Greeting People").lessonType("MIXED").orderIndex(1).available(true).activities(List.of(activity)).build();
        var module=CourseContentResponse.ModuleContent.builder().id(UUID.randomUUID()).code("INTRODUCTIONS")
                .name("Introductions").orderIndex(1).lessons(List.of(lesson)).build();
        when(service.content(id)).thenReturn(CourseContentResponse.builder().courseId(id).courseCode("ENGLISH_COMMUNICATION_A1")
                .courseName("English A1").level(CourseLevel.BEGINNER).modules(List.of(module)).build());
        mvc.perform(get("/api/v1/courses/{courseId}",id)).andExpect(status().isOk()).andExpect(jsonPath("$.name").value("English A1"));
        mvc.perform(get("/api/v1/courses/{courseId}/content",id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.courseId").value(id.toString()))
                .andExpect(jsonPath("$.courseCode").value("ENGLISH_COMMUNICATION_A1"))
                .andExpect(jsonPath("$.modules[0].lessons[0].available").value(true))
                .andExpect(jsonPath("$.modules[0].lessons[0].activities[0].content.question").value("Which sentence is a greeting?"))
                .andExpect(jsonPath("$.modules[0].lessons[0].activities[0].content.options[0].id").value("A"))
                .andExpect(jsonPath("$.modules[0].lessons[0].activities[0].content.correctAnswer").doesNotExist())
                .andExpect(jsonPath("$.modules[0].lessons[0].activities[0].content.correctOptionId").doesNotExist());
    }

    @Test void returnsNotFoundAndValidatesCourseId() throws Exception {
        UUID id=UUID.randomUUID();
        when(service.findOne(id)).thenThrow(new ResponseStatusException(NOT_FOUND,"Course not found"));

        mvc.perform(get("/api/v1/courses/{courseId}",id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Course not found"))
                .andExpect(jsonPath("$.timestamp").isString());
        mvc.perform(get("/api/v1/courses/not-a-uuid"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }
}
