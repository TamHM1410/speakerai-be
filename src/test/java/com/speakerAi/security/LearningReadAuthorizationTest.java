package com.speakerAi.security;

import com.speakerAi.auth.repository.AuthSessionRepository;
import com.speakerAi.auth.repository.UserRepository;
import com.speakerAi.category.controller.CategoryController;
import com.speakerAi.category.service.CategoryQueryService;
import com.speakerAi.course.controller.CourseController;
import com.speakerAi.course.service.CourseQueryService;
import com.speakerAi.domain.controller.LearningDomainController;
import com.speakerAi.domain.service.LearningDomainQueryService;
import com.speakerAi.lesson.controller.LessonController;
import com.speakerAi.lesson.service.LessonQueryService;
import org.junit.jupiter.api.Test;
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

import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(classes = LearningReadAuthorizationTest.TestApplication.class)
@AutoConfigureMockMvc
class LearningReadAuthorizationTest {

    @jakarta.annotation.Resource MockMvc mvc;

    @MockitoBean JwtService jwtService;
    @MockitoBean CustomUserDetailsService userDetailsService;
    @MockitoBean UserRepository userRepository;
    @MockitoBean AuthSessionRepository authSessionRepository;
    @MockitoBean LearningDomainQueryService domainService;
    @MockitoBean CategoryQueryService categoryService;
    @MockitoBean CourseQueryService courseService;
    @MockitoBean LessonQueryService lessonService;

    @Test void preservesCurrentProtectedAndPublicReadBoundaries() throws Exception {
        UUID domainId = UUID.randomUUID();
        UUID lessonId = UUID.randomUUID();
        when(courseService.findAll()).thenReturn(List.of());

        mvc.perform(get("/api/v1/domains")).andExpect(status().isForbidden());
        mvc.perform(get("/api/v1/categories").param("domainId", domainId.toString())).andExpect(status().isForbidden());
        mvc.perform(get("/api/v1/lessons/{lessonId}", lessonId)).andExpect(status().isForbidden());
        mvc.perform(get("/api/v1/courses")).andExpect(status().isOk());
    }

    @SpringBootConfiguration
    @EnableAutoConfiguration(exclude = {
            DataSourceAutoConfiguration.class,
            HibernateJpaAutoConfiguration.class,
            FlywayAutoConfiguration.class
    })
    @Import({
            SecurityConfig.class,
            JwtAuthenticationFilter.class,
            LearningDomainController.class,
            CategoryController.class,
            CourseController.class,
            LessonController.class
    })
    static class TestApplication {
    }
}
