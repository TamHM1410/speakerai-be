package com.speakerAi.theory.service;

import com.speakerAi.theory.dto.response.TheoryContentResponse;
import com.speakerAi.theory.dto.response.TheoryTopicResponse;
import com.speakerAi.theory.entity.TheoryContent;
import com.speakerAi.theory.entity.TheoryTopic;
import com.speakerAi.theory.repository.TheoryContentRepository;
import com.speakerAi.theory.repository.TheoryTopicRepository;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@Lazy
public class TheoryService {

    private final TheoryTopicRepository theoryTopicRepository;
    private final TheoryContentRepository theoryContentRepository;

    public TheoryService(TheoryTopicRepository theoryTopicRepository, TheoryContentRepository theoryContentRepository) {
        this.theoryTopicRepository = theoryTopicRepository;
        this.theoryContentRepository = theoryContentRepository;
    }


    public List<TheoryTopicResponse> getAllTopics() {
        return theoryTopicRepository.findAllByOrderByOrderIndexAsc()
                .stream()
                .map(this::toTopicResponse)
                .toList();
    }

    public List<TheoryContentResponse> getContentsByTopic(UUID topicId) {
        return theoryContentRepository.findByTopicIdOrderById(topicId)
                .stream()
                .map(this::toContentResponse)
                .toList();
    }

    private TheoryTopicResponse toTopicResponse(TheoryTopic topic) {
        return TheoryTopicResponse.builder()
                .id(topic.getId())
                .title(topic.getTitle())
                .category(topic.getCategory())
                .build();
    }

    private TheoryContentResponse toContentResponse(TheoryContent content) {
        return TheoryContentResponse.builder()
                .type(content.getType())
                .content(content.getContent())
                .extraData(content.getExtraData())
                .build();
    }
}
