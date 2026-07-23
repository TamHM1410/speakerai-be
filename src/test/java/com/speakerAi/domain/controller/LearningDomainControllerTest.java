package com.speakerAi.domain.controller;

import com.speakerAi.domain.dto.LearningDomainResponse;
import com.speakerAi.domain.service.LearningDomainQueryService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(LearningDomainController.class)
@AutoConfigureMockMvc(addFilters = false)
class LearningDomainControllerTest {

    @Autowired MockMvc mvc;
    @MockitoBean LearningDomainQueryService service;

    @Test void returnsOrderedDomainResponseShape() throws Exception {
        UUID id = UUID.randomUUID();
        when(service.findActiveDomains()).thenReturn(List.of(LearningDomainResponse.builder()
                .id(id).code("LANGUAGE").name("Languages").orderIndex(1).build()));

        mvc.perform(get("/api/v1/domains"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(id.toString()))
                .andExpect(jsonPath("$[0].code").value("LANGUAGE"))
                .andExpect(jsonPath("$[0].orderIndex").value(1));
    }
}
