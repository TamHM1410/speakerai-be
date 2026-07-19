package com.speakerAi.lesson.entity;

import com.speakerAi.learning.entity.LearningBaseEntity;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.util.UUID;

@Data @NoArgsConstructor @Entity
@Table(name="lessons",uniqueConstraints={@UniqueConstraint(columnNames={"module_id","code"}),@UniqueConstraint(columnNames={"module_id","order_index"})})
public class Lesson extends LearningBaseEntity {
    @Column(name="module_id",nullable=false) private UUID moduleId;
    @Column(nullable=false,length=80) private String code;
    @Column(nullable=false) private String name;
    @Column(columnDefinition="text") private String description;
    @Column(name="lesson_type",nullable=false,length=30) private String lessonType;
    @Column(name="order_index",nullable=false) private int orderIndex;
    @Column(name="passing_score",precision=5,scale=2) private BigDecimal passingScore;
    @Column(name="estimated_minutes",nullable=false) private int estimatedMinutes;
    @Column(nullable=false) private boolean active;
}
