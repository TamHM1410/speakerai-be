package com.speakerAi.domain.mapper;

import com.speakerAi.domain.dto.LearningDomainResponse;
import com.speakerAi.domain.entity.LearningDomain;
import org.springframework.stereotype.Component;

@Component
public class LearningDomainMapper {

    public LearningDomainResponse toResponse(LearningDomain source) {
        return LearningDomainResponse.builder()
                .id(source.getId())
                .code(source.getCode())
                .name(source.getName())
                .description(source.getDescription())
                .iconUrl(source.getIconUrl())
                .orderIndex(source.getOrderIndex())
                .build();
    }
}
