package com.speakerAi.category.mapper;

import com.speakerAi.category.dto.CategoryResponse;
import com.speakerAi.category.entity.Category;
import org.springframework.stereotype.Component;

@Component
public class CategoryMapper {

    public CategoryResponse toResponse(Category source) {
        return CategoryResponse.builder()
                .id(source.getId())
                .domainId(source.getDomainId())
                .parentId(source.getParentId())
                .code(source.getCode())
                .name(source.getName())
                .description(source.getDescription())
                .orderIndex(source.getOrderIndex())
                .build();
    }
}
