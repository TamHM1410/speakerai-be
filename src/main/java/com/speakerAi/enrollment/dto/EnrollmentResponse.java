package com.speakerAi.enrollment.dto;
import lombok.*;
import java.time.Instant;
import java.util.UUID;
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class EnrollmentResponse { private UUID id; private UUID courseId; private String courseName; private String status; private Instant enrolledAt; }
