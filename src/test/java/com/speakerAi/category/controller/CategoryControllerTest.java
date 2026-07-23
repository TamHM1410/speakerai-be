package com.speakerAi.category.controller;

import com.speakerAi.category.dto.CategoryResponse;
import com.speakerAi.category.service.CategoryQueryService;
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

@WebMvcTest(CategoryController.class)
@AutoConfigureMockMvc(addFilters = false)
class CategoryControllerTest {

    @Autowired MockMvc mvc;
    @MockitoBean CategoryQueryService service;

    @Test void returnsCategoriesForDomain() throws Exception {
        UUID domainId = UUID.randomUUID();
        when(service.findActiveCategories(domainId)).thenReturn(List.of(CategoryResponse.builder()
                .id(UUID.randomUUID()).domainId(domainId).code("ENGLISH").name("English").orderIndex(1).build()));

        mvc.perform(get("/api/v1/categories").param("domainId", domainId.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].domainId").value(domainId.toString()))
                .andExpect(jsonPath("$[0].code").value("ENGLISH"));
    }

    @Test void requiresAValidDomainId() throws Exception {
        mvc.perform(get("/api/v1/categories"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
        mvc.perform(get("/api/v1/categories").param("domainId", "not-a-uuid"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }
}
