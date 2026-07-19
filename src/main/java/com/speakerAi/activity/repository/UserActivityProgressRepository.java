package com.speakerAi.activity.repository;
import com.speakerAi.activity.entity.UserActivityProgress;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface UserActivityProgressRepository extends JpaRepository<UserActivityProgress,UUID> {
    Optional<UserActivityProgress> findByUserIdAndActivityId(UUID userId,UUID activityId);
    List<UserActivityProgress> findByUserId(UUID userId);
}
