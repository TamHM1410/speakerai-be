package com.speakerAi.activity.service;

import com.google.gson.*;
import com.speakerAi.activity.dto.*;
import com.speakerAi.activity.entity.*;
import com.speakerAi.activity.repository.*;
import com.speakerAi.enrollment.repository.CourseEnrollmentRepository;
import com.speakerAi.progress.service.ProgressService;
import com.speakerAi.speech.dto.response.SpeakingActivityEvaluation;
import com.speakerAi.speech.service.SpeechEvaluationService;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;

@Service
public class LearnerActivityService {
    private static final long MAX_AUDIO_BYTES = 10 * 1024 * 1024;
    private static final Set<String> AUDIO_TYPES = Set.of("audio/wav","audio/x-wav","audio/mpeg","audio/webm","audio/mp4","audio/x-m4a");
    private final LessonActivityRepository activities; private final UserActivityProgressRepository progress;
    private final CourseEnrollmentRepository enrollments; private final SpeechEvaluationService speech;
    private final Gson gson; private final TransactionTemplate transaction; private final ProgressService aggregates;

    public LearnerActivityService(LessonActivityRepository activities,UserActivityProgressRepository progress,CourseEnrollmentRepository enrollments,SpeechEvaluationService speech,Gson gson,TransactionTemplate transaction,ProgressService aggregates){this.activities=activities;this.progress=progress;this.enrollments=enrollments;this.speech=speech;this.gson=gson;this.transaction=transaction;this.aggregates=aggregates;}

    public ActivitySubmitResponse submit(UUID userId,UUID activityId,ActivitySubmitRequest request){LessonActivity activity=activity(userId,activityId);if(activity.getActivityType()==ActivityType.SPEAKING)throw new IllegalArgumentException("Use speaking submission endpoint");BigDecimal score=activity.getActivityType()==ActivityType.THEORY?BigDecimal.valueOf(100):multipleChoice(activity,request.getAnswer());return save(userId,activity,request.getAnswer(),new JsonObject(),score,request.getLearningSeconds());}

    public ActivitySubmitResponse speaking(UUID userId,UUID activityId,MultipartFile file,int seconds){LessonActivity activity=activity(userId,activityId);if(activity.getActivityType()!=ActivityType.SPEAKING)throw new IllegalArgumentException("Activity is not SPEAKING");if(file.isEmpty()||file.getSize()>MAX_AUDIO_BYTES)throw new IllegalArgumentException("Audio must be between 1 byte and 10 MB");if(file.getContentType()==null||!AUDIO_TYPES.contains(file.getContentType()))throw new IllegalArgumentException("Supported audio types: WAV, MP3, WebM, M4A");JsonObject content=JsonParser.parseString(activity.getContent()).getAsJsonObject();List<String> criteria=new ArrayList<>();content.getAsJsonArray("evaluationCriteria").forEach(value->criteria.add(value.getAsString()));try{SpeakingActivityEvaluation evaluation=speech.evaluateSpeakingActivity(file,content.get("referenceText").getAsString(),criteria);return save(userId,activity,JsonNull.INSTANCE,gson.toJsonTree(evaluation),evaluation.getScore(),seconds);}catch(ResponseStatusException exception){throw exception;}catch(Exception exception){throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,"Speaking evaluator unavailable",exception);}}

    private LessonActivity activity(UUID userId,UUID activityId){LessonActivity activity=activities.findById(activityId).filter(LessonActivity::isActive).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Activity not found"));UUID courseId=activities.findCourseId(activityId).orElseThrow();if(enrollments.findByUserIdAndCourseId(userId,courseId).isEmpty())throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Enrollment required");return activity;}
    private BigDecimal multipleChoice(LessonActivity activity,JsonElement answer){JsonElement expected=JsonParser.parseString(activity.getContent()).getAsJsonObject().get("correctAnswer");return expected!=null&&Objects.equals(expected,answer)?BigDecimal.valueOf(100):BigDecimal.ZERO;}

    private ActivitySubmitResponse save(UUID userId,LessonActivity activity,JsonElement answer,JsonElement result,BigDecimal score,int seconds){return transaction.execute(status->{UserActivityProgress value=progress.findByUserIdAndActivityId(userId,activity.getId()).orElseGet(UserActivityProgress::new);value.setUserId(userId);value.setActivityId(activity.getId());value.setAttemptCount(value.getAttemptCount()+1);value.setLatestScore(score);value.setBestScore(value.getBestScore()==null?score:value.getBestScore().max(score));value.setUserAnswer(gson.toJson(answer));value.setResultData(gson.toJson(result));value.setLearningSeconds(value.getLearningSeconds()+Math.max(0,seconds));value.setStartedAt(value.getStartedAt()==null?Instant.now():value.getStartedAt());value.setLastAttemptedAt(Instant.now());boolean passed=activity.getPassingScore()==null||score.compareTo(activity.getPassingScore())>=0;value.setStatus(passed?"COMPLETED":"IN_PROGRESS");if(passed&&value.getCompletedAt()==null)value.setCompletedAt(Instant.now());progress.saveAndFlush(value);aggregates.recalculate(userId,activity.getId());return ActivitySubmitResponse.builder().score(score).passed(passed).attemptCount(value.getAttemptCount()).result(result).build();});}
}
