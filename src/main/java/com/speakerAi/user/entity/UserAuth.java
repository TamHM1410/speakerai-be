package com.speakerAi.user.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.util.UUID;

@Entity
@Data
@Table(name = "user_auth")
@SuperBuilder
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor(access = AccessLevel.PROTECTED)

public class UserAuth extends BaseEntity {

    @Column(name = "user_id")
    private UUID userId;

    @Column(name = "failed_attempts")
    private int failAttempts;

    @Column(name = "hash_password")
    private String hashPasswordString;
}
