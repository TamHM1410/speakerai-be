package com.speakerAi.activity.entity;

import com.speakerAi.learning.entity.LearningBaseEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Data @NoArgsConstructor @Entity
@Table(name="user_activity_progress",uniqueConstraints=@UniqueConstraint(columnNames={"user_id","activity_id"}))
public class UserActivityProgress extends LearningBaseEntity {
    @Column(name="user_id",nullable=false) private UUID userId;
    @Column(name="activity_id",nullable=false) private UUID activityId;
    @Column(nullable=false,length=30) private String status;
    @Column(name="attempt_count",nullable=false) private int attemptCount;
    @Column(name="latest_score",precision=5,scale=2) private BigDecimal latestScore;
    @Column(name="best_score",precision=5,scale=2) private BigDecimal bestScore;
    @JdbcTypeCode(SqlTypes.JSON) @Column(name="user_answer",columnDefinition="jsonb") private String userAnswer;
    @JdbcTypeCode(SqlTypes.JSON) @Column(name="result_data",columnDefinition="jsonb") private String resultData;
    @Column(name="learning_seconds",nullable=false) private int learningSeconds;
    @Column(name="started_at") private Instant startedAt;
    @Column(name="last_attempted_at") private Instant lastAttemptedAt;
    @Column(name="completed_at") private Instant completedAt;
}
