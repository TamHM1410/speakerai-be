package com.speakerAi.lesson.repository;
import com.speakerAi.lesson.entity.Lesson;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface LessonRepository extends JpaRepository<Lesson,UUID> {
    List<Lesson> findByModuleIdAndActiveTrueOrderByOrderIndexAsc(UUID moduleId);
}
