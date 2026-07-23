package com.speakerAi.domain.repository;
import com.speakerAi.domain.entity.LearningDomain;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;
public interface LearningDomainRepository extends JpaRepository<LearningDomain,UUID> {
    List<LearningDomain> findByActiveTrueOrderByOrderIndexAsc();
}
