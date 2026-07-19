package com.speakerAi.course.service;

import com.speakerAi.activity.repository.LessonActivityRepository;
import com.speakerAi.course.dto.*;
import com.speakerAi.course.dto.CourseContentResponse.*;
import com.speakerAi.course.entity.*;
import com.speakerAi.course.repository.*;
import com.speakerAi.course.mapper.CourseMapper;
import com.speakerAi.lesson.repository.LessonRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;

@Service
@Transactional(readOnly=true)
public class CourseQueryService {
    private final CourseRepository courses;
    private final CourseModuleRepository modules;
    private final LessonRepository lessons;
    private final LessonActivityRepository activities;
    private final CourseMapper mapper;

    public CourseQueryService(CourseRepository courses,CourseModuleRepository modules,LessonRepository lessons,
                              LessonActivityRepository activities,CourseMapper mapper) {
        this.courses=courses;this.modules=modules;this.lessons=lessons;this.activities=activities;this.mapper=mapper;
    }

    public List<CourseSummaryResponse> findAll() {
        return courses.findByStatusOrderByNameAsc(CourseStatus.PUBLISHED).stream().map(mapper::toSummary).toList();
    }

    public CourseSummaryResponse findOne(UUID id) { return mapper.toSummary(published(id)); }

    public CourseContentResponse content(UUID id) {
        Course course=published(id);
        List<ModuleContent> moduleContent=modules.findByCourseIdAndActiveTrueOrderByOrderIndexAsc(id).stream().map(module ->
                mapper.toModule(module,lessons.findByModuleIdAndActiveTrueOrderByOrderIndexAsc(module.getId()).stream().map(lesson ->
                        mapper.toLesson(lesson,activities.findByLessonIdAndActiveTrueOrderByOrderIndexAsc(lesson.getId()).stream()
                                .map(mapper::toActivity).toList())).toList())).toList();
        return mapper.toContent(course,moduleContent);
    }

    private Course published(UUID id) {return courses.findByIdAndStatus(id,CourseStatus.PUBLISHED).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Course not found"));}
}
