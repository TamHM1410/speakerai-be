package com.speakerAi.domain.service;

import com.speakerAi.domain.entity.LearningDomain;
import com.speakerAi.domain.mapper.LearningDomainMapper;
import com.speakerAi.domain.repository.LearningDomainRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LearningDomainQueryServiceTest {

    @Mock LearningDomainRepository repository;
    @Spy LearningDomainMapper mapper = new LearningDomainMapper();
    @InjectMocks LearningDomainQueryService service;

    @Test void mapsRepositoryOrderingToThePublicContract() {
        LearningDomain language = new LearningDomain();
        language.setCode("LANGUAGE");
        language.setName("Languages");
        language.setOrderIndex(1);
        when(repository.findByActiveTrueOrderByOrderIndexAsc()).thenReturn(List.of(language));

        var response = service.findActiveDomains();

        assertEquals(1, response.size());
        assertEquals("LANGUAGE", response.getFirst().getCode());
        assertEquals(1, response.getFirst().getOrderIndex());
    }
}
