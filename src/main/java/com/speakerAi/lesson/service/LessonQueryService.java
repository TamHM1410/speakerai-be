package com.speakerAi.lesson.service;

import com.speakerAi.activity.mapper.ActivityMapper;
import com.speakerAi.activity.repository.LessonActivityRepository;
import com.speakerAi.lesson.dto.LessonDetailResponse;
import com.speakerAi.lesson.entity.Lesson;
import com.speakerAi.lesson.mapper.LessonMapper;
import com.speakerAi.lesson.repository.LessonRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class LessonQueryService {

    private final LessonRepository lessonRepository;
    private final LessonActivityRepository activityRepository;
    private final LessonMapper lessonMapper;
    private final ActivityMapper activityMapper;

    public LessonDetailResponse findOne(UUID lessonId) {
        Lesson lesson = lessonRepository.findByIdAndActiveTrue(lessonId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Lesson not found"));
        return lessonMapper.toDetail(
                lesson,
                activityRepository.findByLessonIdAndActiveTrueOrderByOrderIndexAsc(lessonId).stream()
                        .map(activityMapper::toSummary)
                        .toList()
        );
    }
}
