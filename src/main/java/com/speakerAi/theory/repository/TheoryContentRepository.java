package com.speakerAi.theory.repository;

import com.speakerAi.theory.entity.TheoryContent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface TheoryContentRepository extends JpaRepository<TheoryContent, UUID> {
    List<TheoryContent> findByTopicIdOrderById(UUID topicId);
}
