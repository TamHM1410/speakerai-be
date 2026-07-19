package com.speakerAi.course.entity;

import com.speakerAi.learning.entity.LearningBaseEntity;
import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;
import java.util.UUID;

@Data @NoArgsConstructor @Entity @Table(name="courses")
public class Course extends LearningBaseEntity {
    @Column(name="category_id",nullable=false) private UUID categoryId;
    @Column(nullable=false,unique=true,length=80) private String code;
    @Column(nullable=false) private String name;
    @Column(columnDefinition="text") private String description;
    @Enumerated(EnumType.STRING) @Column(nullable=false,length=30) private CourseLevel level;
    @Column(name="language_code",length=10) private String languageCode;
    @Column(name="thumbnail_url",columnDefinition="text") private String thumbnailUrl;
    @Column(name="estimated_minutes",nullable=false) private int estimatedMinutes;
    @Enumerated(EnumType.STRING) @Column(nullable=false,length=30) private CourseStatus status;
    @Column(name="published_at") private Instant publishedAt;
}
