package com.speakerAi.auth.repository;

import com.speakerAi.auth.entity.AuthSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface AuthSessionRepository extends JpaRepository<AuthSession, UUID> {
    boolean existsByRefreshTokenHash(String refreshTokenHash);

    AuthSession findDistinctFirstByIdAndUserId(UUID id, UUID userId);

    AuthSession findDistinctFirstById(UUID id);
}
