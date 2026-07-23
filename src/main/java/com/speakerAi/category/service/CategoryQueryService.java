package com.speakerAi.category.service;

import com.speakerAi.category.dto.CategoryResponse;
import com.speakerAi.category.mapper.CategoryMapper;
import com.speakerAi.category.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CategoryQueryService {

    private final CategoryRepository repository;
    private final CategoryMapper mapper;

    public List<CategoryResponse> findActiveCategories(UUID domainId) {
        return repository.findByDomainIdAndActiveTrueOrderByOrderIndexAsc(domainId).stream()
                .map(mapper::toResponse)
                .toList();
    }
}
