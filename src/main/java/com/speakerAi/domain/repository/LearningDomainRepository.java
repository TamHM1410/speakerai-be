package com.speakerAi.domain.repository;
import com.speakerAi.domain.entity.LearningDomain;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;
public interface LearningDomainRepository extends JpaRepository<LearningDomain,UUID> {}
