package com.speakerAi.roadmap.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Data
@Builder
public class RoadmapResponse {
    private UUID id;
    private String code;
    private String name;
    private String description;
    private String level;
    private String status;
    private BigDecimal progressPercent;
    private List<CourseItem> courses;

    @Data
    @Builder
    public static class CourseItem {
        private UUID id;
        private String code;
        private String name;
        private int orderIndex;
        private boolean required;
        private BigDecimal progressPercent;
    }
}
