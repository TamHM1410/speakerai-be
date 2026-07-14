package com.speakerAi.practice.repository;

import com.speakerAi.practice.entity.PracticeRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository

public interface PracticeRecordRepository extends JpaRepository<PracticeRecord, UUID> {
    List<PracticeRecord> findByUserIdOrderByCreatedAtDesc(UUID userId);
}
