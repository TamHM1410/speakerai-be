package com.speakerAi.enrollment.repository;
import com.speakerAi.enrollment.entity.CourseEnrollment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface CourseEnrollmentRepository extends JpaRepository<CourseEnrollment,UUID> {
    Optional<CourseEnrollment> findByUserIdAndCourseId(UUID userId,UUID courseId);
    List<CourseEnrollment> findByUserIdOrderByUpdatedAtDesc(UUID userId);
}
