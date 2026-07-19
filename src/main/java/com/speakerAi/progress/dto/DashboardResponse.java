package com.speakerAi.progress.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
public class DashboardResponse {
    private int currentStreak;
    private int longestStreak;
    private long totalLearningSeconds;
    private int totalLessonsCompleted;
    private int totalActivitiesCompleted;
    private BigDecimal averageScore;
    private List<CourseProgressResponse> courses;
}
