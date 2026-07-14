package com.speakerAi.theory.repository;

import com.speakerAi.theory.entity.TheoryTopic;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface TheoryTopicRepository extends JpaRepository<TheoryTopic, UUID> {
    List<TheoryTopic> findAllByOrderByOrderIndexAsc();
}
