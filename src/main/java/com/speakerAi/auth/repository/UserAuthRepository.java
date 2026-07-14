package com.speakerAi.auth.repository;

import com.speakerAi.user.entity.UserAuth;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository

public interface UserAuthRepository extends JpaRepository<UserAuth, UUID> {
    UserAuth findDistinctFirstByUserId(UUID userId);
}
