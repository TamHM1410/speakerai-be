package com.speakerAi.progress.dto;import lombok.*;import java.math.BigDecimal;import java.util.UUID;
@Data @Builder @NoArgsConstructor @AllArgsConstructor public class CourseProgressResponse {private UUID courseId;private String courseName;private String status;private BigDecimal progressPercent;private int completedModules;private int totalModules;}
