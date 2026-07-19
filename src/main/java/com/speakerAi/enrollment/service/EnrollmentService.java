package com.speakerAi.enrollment.service;
import com.speakerAi.course.entity.CourseStatus;
import com.speakerAi.course.repository.CourseRepository;
import com.speakerAi.enrollment.dto.EnrollmentResponse;
import com.speakerAi.enrollment.entity.CourseEnrollment;
import com.speakerAi.enrollment.repository.CourseEnrollmentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import java.time.Instant;
import java.util.*;

@Service public class EnrollmentService {
    private final CourseEnrollmentRepository enrollments;private final CourseRepository courses;
    public EnrollmentService(CourseEnrollmentRepository enrollments,CourseRepository courses){this.enrollments=enrollments;this.courses=courses;}
    @Transactional public EnrollmentResponse enroll(UUID userId,UUID courseId){var course=courses.findByIdAndStatus(courseId,CourseStatus.PUBLISHED).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Course not found"));var entity=enrollments.findByUserIdAndCourseId(userId,courseId).orElseGet(()->{var e=new CourseEnrollment();e.setUserId(userId);e.setCourseId(courseId);e.setStatus("ENROLLED");e.setEnrolledAt(Instant.now());return enrollments.save(e);});return map(entity,course.getName());}
    @Transactional(readOnly=true) public List<EnrollmentResponse> mine(UUID userId){return enrollments.findByUserIdOrderByUpdatedAtDesc(userId).stream().map(e->map(e,courses.findById(e.getCourseId()).map(c->c.getName()).orElse("Unknown"))).toList();}
    private EnrollmentResponse map(CourseEnrollment e,String name){return EnrollmentResponse.builder().id(e.getId()).courseId(e.getCourseId()).courseName(name).status(e.getStatus()).enrolledAt(e.getEnrolledAt()).build();}
}
