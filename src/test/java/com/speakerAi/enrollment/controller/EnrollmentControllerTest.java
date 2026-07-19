package com.speakerAi.enrollment.controller;

import com.speakerAi.enrollment.dto.EnrollmentResponse;
import com.speakerAi.enrollment.service.EnrollmentService;
import com.speakerAi.security.CustomUserDetail;
import org.junit.jupiter.api.Test;
import java.util.List;import java.util.UUID;
import static org.junit.jupiter.api.Assertions.assertSame;import static org.mockito.Mockito.*;
class EnrollmentControllerTest {
 @Test void delegatesEnrollmentForAuthenticatedUser(){EnrollmentService service=mock(EnrollmentService.class);CustomUserDetail user=mock(CustomUserDetail.class);UUID userId=UUID.randomUUID(),courseId=UUID.randomUUID();EnrollmentResponse expected=EnrollmentResponse.builder().courseId(courseId).build();when(user.getUserId()).thenReturn(userId);when(service.enroll(userId,courseId)).thenReturn(expected);assertSame(expected,new EnrollmentController(service).enroll(user,courseId));}
 @Test void delegatesMyEnrollments(){EnrollmentService service=mock(EnrollmentService.class);CustomUserDetail user=mock(CustomUserDetail.class);UUID userId=UUID.randomUUID();List<EnrollmentResponse> expected=List.of();when(user.getUserId()).thenReturn(userId);when(service.mine(userId)).thenReturn(expected);assertSame(expected,new EnrollmentController(service).mine(user));}
}
