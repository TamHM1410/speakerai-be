package com.speakerAi.enrollment.entity;

import com.speakerAi.learning.entity.LearningBaseEntity;
import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;
import java.util.UUID;

@Data @NoArgsConstructor @Entity
@Table(name="course_enrollments",uniqueConstraints=@UniqueConstraint(columnNames={"user_id","course_id"}))
public class CourseEnrollment extends LearningBaseEntity {
    @Column(name="user_id",nullable=false) private UUID userId;
    @Column(name="course_id",nullable=false) private UUID courseId;
    @Column(nullable=false,length=30) private String status;
    @Column(name="enrolled_at",nullable=false) private Instant enrolledAt;
    @Column(name="started_at") private Instant startedAt;
    @Column(name="completed_at") private Instant completedAt;
    @Column(name="last_accessed_at") private Instant lastAccessedAt;
}
