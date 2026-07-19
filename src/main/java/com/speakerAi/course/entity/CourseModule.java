package com.speakerAi.course.entity;

import com.speakerAi.learning.entity.LearningBaseEntity;
import jakarta.persistence.*;
import lombok.*;
import java.util.UUID;

@Data @NoArgsConstructor @Entity
@Table(name="course_modules",uniqueConstraints={@UniqueConstraint(columnNames={"course_id","code"}),@UniqueConstraint(columnNames={"course_id","order_index"})})
public class CourseModule extends LearningBaseEntity {
    @Column(name="course_id",nullable=false) private UUID courseId;
    @Column(nullable=false,length=80) private String code;
    @Column(nullable=false) private String name;
    @Column(columnDefinition="text") private String description;
    @Column(name="order_index",nullable=false) private int orderIndex;
    @Column(name="estimated_minutes",nullable=false) private int estimatedMinutes;
    @Column(nullable=false) private boolean active;
}
