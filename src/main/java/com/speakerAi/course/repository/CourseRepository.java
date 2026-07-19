package com.speakerAi.course.repository;
import com.speakerAi.course.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface CourseRepository extends JpaRepository<Course,UUID> {
    List<Course> findByStatusOrderByNameAsc(CourseStatus status);
    Optional<Course> findByIdAndStatus(UUID id,CourseStatus status);
}
