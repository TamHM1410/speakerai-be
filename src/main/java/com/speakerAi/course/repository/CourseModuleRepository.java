package com.speakerAi.course.repository;
import com.speakerAi.course.entity.CourseModule;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface CourseModuleRepository extends JpaRepository<CourseModule,UUID> {
    List<CourseModule> findByCourseIdAndActiveTrueOrderByOrderIndexAsc(UUID courseId);
}
