package com.speakerAi.course.dto;

import com.google.gson.JsonElement;
import com.speakerAi.activity.entity.ActivityType;
import lombok.*;
import java.math.BigDecimal;
import java.util.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class CourseContentResponse {
    private UUID courseId;
    private String courseName;
    private List<ModuleContent> modules;

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class ModuleContent {
        private UUID id; private String code; private String name; private int orderIndex; private List<LessonContent> lessons;
    }
    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class LessonContent {
        private UUID id; private String code; private String name; private String lessonType; private int orderIndex;
        private BigDecimal passingScore; private List<ActivityContent> activities;
    }
    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class ActivityContent {
        private UUID id; private ActivityType type; private String title; private String instruction; private JsonElement content;
        private int orderIndex; private boolean required; private BigDecimal passingScore; private int estimatedSeconds;
    }
}
