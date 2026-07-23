package com.speakerAi.activity.repository;
import com.speakerAi.activity.entity.LessonActivity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.*;
public interface LessonActivityRepository extends JpaRepository<LessonActivity,UUID> {
    List<LessonActivity> findByLessonIdAndActiveTrueOrderByOrderIndexAsc(UUID lessonId);
    List<LessonActivity> findByLessonIdInAndActiveTrueOrderByLessonIdAscOrderIndexAsc(Collection<UUID> lessonIds);
    @Query(value="SELECT m.course_id FROM lesson_activities a JOIN lessons l ON l.id=a.lesson_id JOIN course_modules m ON m.id=l.module_id WHERE a.id=:activityId",nativeQuery=true)
    Optional<UUID> findCourseId(UUID activityId);
}
