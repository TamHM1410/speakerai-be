package com.speakerAi.roadmap.service;

import com.speakerAi.roadmap.dto.RoadmapResponse;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
public class RoadmapService {
    private final JdbcTemplate jdbc;

    public RoadmapService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Transactional(readOnly = true)
    public List<RoadmapResponse> list() {
        return jdbc.query("SELECT id,code,name,description,level,status FROM roadmaps WHERE status='PUBLISHED' ORDER BY name",
                (row, index) -> map(row.getObject("id", UUID.class), row.getString("code"), row.getString("name"),
                        row.getString("description"), row.getString("level"), row.getString("status"), null));
    }

    @Transactional(readOnly = true)
    public RoadmapResponse detail(UUID roadmapId, UUID userId) {
        List<RoadmapResponse> found = jdbc.query("SELECT id,code,name,description,level,status FROM roadmaps WHERE id=? AND status='PUBLISHED'",
                (row, index) -> map(row.getObject("id", UUID.class), row.getString("code"), row.getString("name"),
                        row.getString("description"), row.getString("level"), row.getString("status"), userId), roadmapId);
        if (found.isEmpty()) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Roadmap not found");
        return found.getFirst();
    }

    @Transactional
    public RoadmapResponse start(UUID roadmapId, UUID userId) {
        detail(roadmapId, userId);
        jdbc.update("INSERT INTO user_roadmap_progress(id,user_id,roadmap_id,status,progress_percent,started_at,last_accessed_at) VALUES(?,?,?,'IN_PROGRESS',0,now(),now()) ON CONFLICT(user_id,roadmap_id) DO UPDATE SET last_accessed_at=now(),updated_at=now()",
                UUID.randomUUID(), userId, roadmapId);
        return detail(roadmapId, userId);
    }

    private RoadmapResponse map(UUID id, String code, String name, String description, String level, String status, UUID userId) {
        BigDecimal progress = userId == null ? null : jdbc.query("SELECT progress_percent FROM user_roadmap_progress WHERE user_id=? AND roadmap_id=?",
                row -> row.next() ? row.getBigDecimal(1) : BigDecimal.ZERO, userId, id);
        List<RoadmapResponse.CourseItem> courses = jdbc.query("SELECT c.id,c.code,c.name,rc.order_index,rc.required,COALESCE(p.progress_percent,0) FROM roadmap_courses rc JOIN courses c ON c.id=rc.course_id LEFT JOIN user_course_progress p ON p.course_id=c.id AND p.user_id=? WHERE rc.roadmap_id=? AND c.status='PUBLISHED' ORDER BY rc.order_index",
                (row, index) -> RoadmapResponse.CourseItem.builder().id(row.getObject(1, UUID.class)).code(row.getString(2))
                        .name(row.getString(3)).orderIndex(row.getInt(4)).required(row.getBoolean(5))
                        .progressPercent(row.getBigDecimal(6)).build(), userId, id);
        return RoadmapResponse.builder().id(id).code(code).name(name).description(description).level(level)
                .status(status).progressPercent(progress).courses(courses).build();
    }
}
