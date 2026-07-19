package com.speakerAi.course.controller;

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
import java.util.*;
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
        when(service.content(id)).thenReturn(CourseContentResponse.builder().courseId(id).courseName("English A1").modules(List.of()).build());
        mvc.perform(get("/api/v1/courses/{courseId}",id)).andExpect(status().isOk()).andExpect(jsonPath("$.name").value("English A1"));
        mvc.perform(get("/api/v1/courses/{courseId}/content",id)).andExpect(status().isOk()).andExpect(jsonPath("$.courseId").value(id.toString())).andExpect(jsonPath("$.modules").isArray());
    }
}
