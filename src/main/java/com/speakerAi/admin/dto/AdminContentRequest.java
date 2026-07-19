package com.speakerAi.admin.dto;

import com.google.gson.JsonElement;
import com.speakerAi.activity.entity.ActivityType;
import com.speakerAi.course.entity.CourseLevel;
import com.speakerAi.course.entity.CourseStatus;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.math.BigDecimal;
import java.util.UUID;

@Data
public class AdminContentRequest {
    private UUID parentId;
    @NotBlank private String code;
    @NotBlank private String name;
    private String description;
    private CourseLevel level;
    private CourseStatus status;
    private String languageCode;
    private String thumbnailUrl;
    private int orderIndex;
    private int estimatedMinutes;
    private int estimatedSeconds;
    private boolean active = true;
    private boolean required = true;
    private String lessonType;
    private ActivityType activityType;
    private String instruction;
    private BigDecimal passingScore;
    private JsonElement content;
}
