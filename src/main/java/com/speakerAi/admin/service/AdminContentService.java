package com.speakerAi.admin.service;

import com.google.gson.Gson;
import com.speakerAi.activity.validation.ActivityContentValidator;
import com.speakerAi.admin.dto.AdminContentRequest;
import com.speakerAi.course.entity.CourseLevel;
import com.speakerAi.course.entity.CourseStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
public class AdminContentService {
    private final JdbcTemplate jdbc;
    private final Gson gson;
    private final ActivityContentValidator validator;

    public AdminContentService(JdbcTemplate jdbc, Gson gson, ActivityContentValidator validator) {
        this.jdbc = jdbc; this.gson = gson; this.validator = validator;
    }

    @Transactional public UUID createDomain(AdminContentRequest r) { UUID id=UUID.randomUUID(); jdbc.update("INSERT INTO learning_domains(id,code,name,description,order_index,active) VALUES(?,?,?,?,?,?)",id,r.getCode(),r.getName(),r.getDescription(),r.getOrderIndex(),r.isActive()); return id; }
    @Transactional public UUID createCategory(AdminContentRequest r) { requireParent(r); UUID id=UUID.randomUUID(); jdbc.update("INSERT INTO categories(id,domain_id,parent_id,code,name,description,order_index,active) VALUES(?,?,?,?,?,?,?,?)",id,r.getParentId(),null,r.getCode(),r.getName(),r.getDescription(),r.getOrderIndex(),r.isActive()); return id; }
    @Transactional public UUID createCourse(AdminContentRequest r) { requireParent(r); UUID id=UUID.randomUUID(); CourseLevel level=r.getLevel()==null?CourseLevel.BEGINNER:r.getLevel(); CourseStatus status=r.getStatus()==null?CourseStatus.DRAFT:r.getStatus(); jdbc.update("INSERT INTO courses(id,category_id,code,name,description,level,language_code,thumbnail_url,estimated_minutes,status,published_at) VALUES(?,?,?,?,?,?,?,?,?,?,?)",id,r.getParentId(),r.getCode(),r.getName(),r.getDescription(),level.name(),r.getLanguageCode(),r.getThumbnailUrl(),r.getEstimatedMinutes(),status.name(),status==CourseStatus.PUBLISHED?Instant.now():null); return id; }
    @Transactional public UUID createModule(AdminContentRequest r) { requireParent(r); UUID id=UUID.randomUUID(); jdbc.update("INSERT INTO course_modules(id,course_id,code,name,description,order_index,estimated_minutes,active) VALUES(?,?,?,?,?,?,?,?)",id,r.getParentId(),r.getCode(),r.getName(),r.getDescription(),r.getOrderIndex(),r.getEstimatedMinutes(),r.isActive()); return id; }
    @Transactional public UUID createLesson(AdminContentRequest r) { requireParent(r); UUID id=UUID.randomUUID(); jdbc.update("INSERT INTO lessons(id,module_id,code,name,description,lesson_type,order_index,passing_score,estimated_minutes,active) VALUES(?,?,?,?,?,?,?,?,?,?)",id,r.getParentId(),r.getCode(),r.getName(),r.getDescription(),r.getLessonType()==null?"MIXED":r.getLessonType(),r.getOrderIndex(),r.getPassingScore(),r.getEstimatedMinutes(),r.isActive()); return id; }
    @Transactional public UUID createActivity(AdminContentRequest r) { requireParent(r); if(r.getActivityType()==null)throw new IllegalArgumentException("activityType is required"); String json=gson.toJson(r.getContent()); validator.validate(r.getActivityType(),json); UUID id=UUID.randomUUID(); jdbc.update("INSERT INTO lesson_activities(id,lesson_id,activity_type,title,instruction,content,order_index,required,passing_score,estimated_seconds,active) VALUES(?,?,?,?,?,?::jsonb,?,?,?,?,?)",id,r.getParentId(),r.getActivityType().name(),r.getName(),r.getInstruction(),json,r.getOrderIndex(),r.isRequired(),r.getPassingScore(),r.getEstimatedSeconds(),r.isActive()); return id; }
    @Transactional public void updateCourseStatus(UUID id, CourseStatus status) { if(status==CourseStatus.PUBLISHED){Integer count=jdbc.queryForObject("SELECT count(*) FROM course_modules m JOIN lessons l ON l.module_id=m.id JOIN lesson_activities a ON a.lesson_id=l.id WHERE m.course_id=? AND m.active AND l.active AND a.active",Integer.class,id);if(count==null||count==0)throw new IllegalArgumentException("A published course needs active content");} jdbc.update("UPDATE courses SET status=?,published_at=CASE WHEN ?='PUBLISHED' THEN COALESCE(published_at,now()) ELSE published_at END,updated_at=now() WHERE id=?",status.name(),status.name(),id); }
    private void requireParent(AdminContentRequest r){if(r.getParentId()==null)throw new IllegalArgumentException("parentId is required");}
}
