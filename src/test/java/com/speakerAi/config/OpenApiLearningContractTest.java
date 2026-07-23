package com.speakerAi.config;

import com.speakerAi.category.controller.CategoryController;
import com.speakerAi.category.service.CategoryQueryService;
import com.speakerAi.course.controller.CourseController;
import com.speakerAi.course.service.CourseQueryService;
import com.speakerAi.domain.controller.LearningDomainController;
import com.speakerAi.domain.service.LearningDomainQueryService;
import com.speakerAi.lesson.controller.LessonController;
import com.speakerAi.lesson.service.LessonQueryService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.flyway.FlywayAutoConfiguration;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(classes = OpenApiLearningContractTest.TestApplication.class)
@AutoConfigureMockMvc(addFilters = false)
class OpenApiLearningContractTest {

    @Autowired MockMvc mvc;

    @MockitoBean LearningDomainQueryService domainService;
    @MockitoBean CategoryQueryService categoryService;
    @MockitoBean CourseQueryService courseService;
    @MockitoBean LessonQueryService lessonService;

    @Test void generatesAllLearningReadPathsAndOnlyPublicActivitySchemas() throws Exception {
        String document = mvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/v1/domains'].get").exists())
                .andExpect(jsonPath("$.paths['/api/v1/categories'].get.parameters[0].name").value("domainId"))
                .andExpect(jsonPath("$.paths['/api/v1/courses'].get").exists())
                .andExpect(jsonPath("$.paths['/api/v1/courses/{courseId}'].get").exists())
                .andExpect(jsonPath("$.paths['/api/v1/courses/{courseId}/content'].get").exists())
                .andExpect(jsonPath("$.paths['/api/v1/lessons/{lessonId}'].get").exists())
                .andExpect(jsonPath("$.paths['/api/v1/domains'].get.security[0].bearerAuth").isArray())
                .andExpect(jsonPath("$.paths['/api/v1/lessons/{lessonId}'].get.security[0].bearerAuth").isArray())
                .andExpect(jsonPath("$.paths['/api/v1/domains'].get.responses['403']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/lessons/{lessonId}'].get.responses['404']").exists())
                .andReturn()
                .getResponse()
                .getContentAsString();

        assertTrue(document.contains("TheoryActivityContent"));
        assertTrue(document.contains("MultipleChoiceActivityContent"));
        assertTrue(document.contains("SpeakingActivityContent"));
        assertFalse(document.contains("InternalMultipleChoiceContent"));
        assertFalse(document.contains("correctOptionId"));
        assertFalse(document.contains("correctAnswer"));
        assertFalse(document.contains("evaluationCriteria"));
        assertFalse(document.contains("modelInstructions"));
    }

    @Test void servesSwaggerUiAtTheDocumentedPath() throws Exception {
        mvc.perform(get("/swagger-ui/index.html"))
                .andExpect(status().isOk());
        mvc.perform(get("/swagger-ui.html"))
                .andExpect(status().is3xxRedirection());
    }

    @SpringBootConfiguration
    @EnableAutoConfiguration(exclude = {
            DataSourceAutoConfiguration.class,
            HibernateJpaAutoConfiguration.class,
            FlywayAutoConfiguration.class
    })
    @Import({
            OpenApiConfig.class,
            LearningDomainController.class,
            CategoryController.class,
            CourseController.class,
            LessonController.class
    })
    static class TestApplication {
    }
}
