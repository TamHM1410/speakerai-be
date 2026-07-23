package com.speakerAi.category.service;

import com.speakerAi.category.entity.Category;
import com.speakerAi.category.mapper.CategoryMapper;
import com.speakerAi.category.repository.CategoryRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CategoryQueryServiceTest {

    @Mock CategoryRepository repository;
    @Spy CategoryMapper mapper = new CategoryMapper();
    @InjectMocks CategoryQueryService service;

    @Test void filtersByDomainAndMapsCategory() {
        UUID domainId = UUID.randomUUID();
        Category category = new Category();
        category.setDomainId(domainId);
        category.setCode("ENGLISH");
        category.setName("English");
        category.setOrderIndex(1);
        when(repository.findByDomainIdAndActiveTrueOrderByOrderIndexAsc(domainId)).thenReturn(List.of(category));

        var response = service.findActiveCategories(domainId);

        assertEquals("ENGLISH", response.getFirst().getCode());
        assertEquals(domainId, response.getFirst().getDomainId());
    }
}
