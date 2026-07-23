package com.speakerAi.domain.service;

import com.speakerAi.domain.dto.LearningDomainResponse;
import com.speakerAi.domain.mapper.LearningDomainMapper;
import com.speakerAi.domain.repository.LearningDomainRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class LearningDomainQueryService {

    private final LearningDomainRepository repository;
    private final LearningDomainMapper mapper;

    public List<LearningDomainResponse> findActiveDomains() {
        return repository.findByActiveTrueOrderByOrderIndexAsc().stream()
                .map(mapper::toResponse)
                .toList();
    }
}
