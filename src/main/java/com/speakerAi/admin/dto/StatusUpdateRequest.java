package com.speakerAi.admin.dto;

import com.speakerAi.course.entity.CourseStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class StatusUpdateRequest {
    @NotNull private CourseStatus status;
}
