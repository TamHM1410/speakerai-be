package com.speakerAi.progress.service;

import com.speakerAi.progress.dto.CourseProgressResponse;
import com.speakerAi.progress.dto.DashboardResponse;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class ProgressService {
    private final JdbcTemplate jdbc;

    public ProgressService(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    @Transactional
    public void recalculate(UUID userId, UUID activityId) {
        Map<String, Object> ids = jdbc.queryForMap("SELECT a.lesson_id,l.module_id,m.course_id FROM lesson_activities a JOIN lessons l ON l.id=a.lesson_id JOIN course_modules m ON m.id=l.module_id WHERE a.id=?", activityId);
        UUID lessonId = (UUID) ids.get("lesson_id");
        UUID moduleId = (UUID) ids.get("module_id");
        UUID courseId = (UUID) ids.get("course_id");

        BigDecimal lessonPercent = percent("SELECT count(*) FILTER(WHERE p.status='COMPLETED')*100.0/NULLIF(count(*),0) FROM lesson_activities a LEFT JOIN user_activity_progress p ON p.activity_id=a.id AND p.user_id=? WHERE a.lesson_id=? AND a.active AND a.required", userId, lessonId);
        jdbc.update("INSERT INTO user_lesson_progress(id,user_id,lesson_id,current_activity_id,status,progress_percent,attempt_count,started_at,last_accessed_at,completed_at) VALUES(?,?,?,?,?,?,1,now(),now(),CASE WHEN ?=100 THEN now() END) ON CONFLICT(user_id,lesson_id) DO UPDATE SET current_activity_id=EXCLUDED.current_activity_id,status=EXCLUDED.status,progress_percent=EXCLUDED.progress_percent,attempt_count=user_lesson_progress.attempt_count+1,last_accessed_at=now(),completed_at=CASE WHEN EXCLUDED.progress_percent=100 THEN COALESCE(user_lesson_progress.completed_at,now()) END,updated_at=now()", UUID.randomUUID(),userId,lessonId,activityId,state(lessonPercent),lessonPercent,lessonPercent);

        BigDecimal modulePercent = percent("SELECT count(*) FILTER(WHERE p.status='COMPLETED')*100.0/NULLIF(count(*),0) FROM lessons l LEFT JOIN user_lesson_progress p ON p.lesson_id=l.id AND p.user_id=? WHERE l.module_id=? AND l.active", userId, moduleId);
        jdbc.update("INSERT INTO user_module_progress(id,user_id,module_id,status,progress_percent,completed_lessons,total_lessons,started_at,last_accessed_at,completed_at) SELECT ?,?,?,?, ?,count(*) FILTER(WHERE p.status='COMPLETED'),count(*),now(),now(),CASE WHEN ?=100 THEN now() END FROM lessons l LEFT JOIN user_lesson_progress p ON p.lesson_id=l.id AND p.user_id=? WHERE l.module_id=? AND l.active ON CONFLICT(user_id,module_id) DO UPDATE SET status=EXCLUDED.status,progress_percent=EXCLUDED.progress_percent,completed_lessons=EXCLUDED.completed_lessons,total_lessons=EXCLUDED.total_lessons,last_accessed_at=now(),completed_at=EXCLUDED.completed_at,updated_at=now()", UUID.randomUUID(),userId,moduleId,state(modulePercent),modulePercent,modulePercent,userId,moduleId);

        BigDecimal coursePercent = percent("SELECT count(*) FILTER(WHERE p.status='COMPLETED')*100.0/NULLIF(count(*),0) FROM course_modules m LEFT JOIN user_module_progress p ON p.module_id=m.id AND p.user_id=? WHERE m.course_id=? AND m.active", userId, courseId);
        jdbc.update("INSERT INTO user_course_progress(id,user_id,course_id,status,progress_percent,completed_modules,total_modules,started_at,last_accessed_at,completed_at) SELECT ?,?,?,?, ?,count(*) FILTER(WHERE p.status='COMPLETED'),count(*),now(),now(),CASE WHEN ?=100 THEN now() END FROM course_modules m LEFT JOIN user_module_progress p ON p.module_id=m.id AND p.user_id=? WHERE m.course_id=? AND m.active ON CONFLICT(user_id,course_id) DO UPDATE SET status=EXCLUDED.status,progress_percent=EXCLUDED.progress_percent,completed_modules=EXCLUDED.completed_modules,total_modules=EXCLUDED.total_modules,last_accessed_at=now(),completed_at=EXCLUDED.completed_at,updated_at=now()", UUID.randomUUID(),userId,courseId,state(coursePercent),coursePercent,coursePercent,userId,courseId);
        refreshRoadmaps(userId, courseId);
        refreshSummary(userId);
    }

    @Transactional(readOnly = true)
    public List<CourseProgressResponse> mine(UUID userId) {
        return jdbc.query("SELECT p.course_id,c.name,p.status,p.progress_percent,p.completed_modules,p.total_modules FROM user_course_progress p JOIN courses c ON c.id=p.course_id WHERE p.user_id=? ORDER BY p.last_accessed_at DESC", (row,index) -> CourseProgressResponse.builder().courseId(row.getObject(1,UUID.class)).courseName(row.getString(2)).status(row.getString(3)).progressPercent(row.getBigDecimal(4)).completedModules(row.getInt(5)).totalModules(row.getInt(6)).build(), userId);
    }

    public CourseProgressResponse one(UUID userId, UUID courseId) {
        return mine(userId).stream().filter(progress -> progress.getCourseId().equals(courseId)).findFirst().orElse(CourseProgressResponse.builder().courseId(courseId).status("NOT_STARTED").progressPercent(BigDecimal.ZERO).build());
    }

    @Transactional(readOnly = true)
    public DashboardResponse dashboard(UUID userId) {
        List<Map<String,Object>> rows = jdbc.queryForList("SELECT current_streak,longest_streak,total_learning_seconds,total_lessons_completed,total_activities_completed,average_score FROM user_learning_progress WHERE user_id=?", userId);
        if (rows.isEmpty()) return DashboardResponse.builder().averageScore(BigDecimal.ZERO).courses(mine(userId)).build();
        Map<String,Object> row = rows.getFirst();
        return DashboardResponse.builder().currentStreak(((Number)row.get("current_streak")).intValue()).longestStreak(((Number)row.get("longest_streak")).intValue()).totalLearningSeconds(((Number)row.get("total_learning_seconds")).longValue()).totalLessonsCompleted(((Number)row.get("total_lessons_completed")).intValue()).totalActivitiesCompleted(((Number)row.get("total_activities_completed")).intValue()).averageScore((BigDecimal)row.get("average_score")).courses(mine(userId)).build();
    }

    private void refreshRoadmaps(UUID userId, UUID courseId) {
        for (UUID roadmapId : jdbc.query("SELECT roadmap_id FROM roadmap_courses WHERE course_id=?", (row,index) -> row.getObject(1,UUID.class), courseId)) {
            BigDecimal value = percent("SELECT count(*) FILTER(WHERE p.status='COMPLETED')*100.0/NULLIF(count(*),0) FROM roadmap_courses rc LEFT JOIN user_course_progress p ON p.course_id=rc.course_id AND p.user_id=? WHERE rc.roadmap_id=? AND rc.required", userId, roadmapId);
            jdbc.update("INSERT INTO user_roadmap_progress(id,user_id,roadmap_id,status,progress_percent,started_at,last_accessed_at,completed_at) VALUES(?,?,?,?,?,now(),now(),CASE WHEN ?=100 THEN now() END) ON CONFLICT(user_id,roadmap_id) DO UPDATE SET status=EXCLUDED.status,progress_percent=EXCLUDED.progress_percent,last_accessed_at=now(),completed_at=EXCLUDED.completed_at,updated_at=now()", UUID.randomUUID(),userId,roadmapId,state(value),value,value);
        }
    }

    private void refreshSummary(UUID userId) {
        jdbc.update("INSERT INTO user_learning_progress(id,user_id,current_streak,longest_streak,total_learning_seconds,total_lessons_completed,total_activities_completed,average_score,last_learning_date) VALUES(?,?,1,1,(SELECT COALESCE(sum(learning_seconds),0) FROM user_activity_progress WHERE user_id=?),(SELECT count(*) FROM user_lesson_progress WHERE user_id=? AND status='COMPLETED'),(SELECT count(*) FROM user_activity_progress WHERE user_id=? AND status='COMPLETED'),(SELECT COALESCE(avg(latest_score),0) FROM user_activity_progress WHERE user_id=?),current_date) ON CONFLICT(user_id) DO UPDATE SET current_streak=CASE WHEN user_learning_progress.last_learning_date=current_date THEN user_learning_progress.current_streak WHEN user_learning_progress.last_learning_date=current_date-1 THEN user_learning_progress.current_streak+1 ELSE 1 END,longest_streak=GREATEST(user_learning_progress.longest_streak,CASE WHEN user_learning_progress.last_learning_date=current_date-1 THEN user_learning_progress.current_streak+1 ELSE user_learning_progress.current_streak END),total_learning_seconds=EXCLUDED.total_learning_seconds,total_lessons_completed=EXCLUDED.total_lessons_completed,total_activities_completed=EXCLUDED.total_activities_completed,average_score=EXCLUDED.average_score,last_learning_date=current_date,updated_at=now()", UUID.randomUUID(),userId,userId,userId,userId,userId);
    }

    private BigDecimal percent(String sql, Object... args) { BigDecimal value=jdbc.queryForObject(sql,BigDecimal.class,args); return value==null?BigDecimal.ZERO:value.setScale(2,RoundingMode.HALF_UP); }
    private String state(BigDecimal value) { return value.compareTo(BigDecimal.valueOf(100))==0?"COMPLETED":"IN_PROGRESS"; }
}
