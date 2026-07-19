package com.speakerAi.activity.entity;

import com.speakerAi.learning.entity.LearningBaseEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.math.BigDecimal;
import java.util.UUID;

@Data @NoArgsConstructor @Entity
@Table(name="lesson_activities",uniqueConstraints=@UniqueConstraint(columnNames={"lesson_id","order_index"}))
public class LessonActivity extends LearningBaseEntity {
    @Column(name="lesson_id",nullable=false) private UUID lessonId;
    @Enumerated(EnumType.STRING) @Column(name="activity_type",nullable=false,length=40) private ActivityType activityType;
    @Column(nullable=false) private String title;
    @Column(columnDefinition="text") private String instruction;
    @JdbcTypeCode(SqlTypes.JSON) @Column(nullable=false,columnDefinition="jsonb") private String content;
    @Column(name="order_index",nullable=false) private int orderIndex;
    @Column(nullable=false) private boolean required;
    @Column(name="passing_score",precision=5,scale=2) private BigDecimal passingScore;
    @Column(name="estimated_seconds",nullable=false) private int estimatedSeconds;
    @Column(nullable=false) private boolean active;
}
