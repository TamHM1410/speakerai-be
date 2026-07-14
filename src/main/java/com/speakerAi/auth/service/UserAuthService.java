package com.speakerAi.auth.service;

import com.google.gson.Gson;
import com.speakerAi.auth.repository.UserAuthRepository;
import com.speakerAi.auth.repository.UserRepository;
import com.speakerAi.common.constant.UserStatus;
import com.speakerAi.user.entity.User;
import com.speakerAi.user.entity.UserAuth;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;


@Service
@AllArgsConstructor
public class UserAuthService {

    private final UserAuthRepository userAuthRepository;
    private final UserRepository userRepository;

    public void createUserAuth(User user) {
        if (user == null || user.getId() == null) {
            return;
        }

        Map<String, String> hashPass = new HashMap<>();

        hashPass.put(user.getPassword(), LocalDateTime.now().toString());

        UserAuth userAuth = UserAuth.builder()
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .hashPasswordString(new Gson().toJson(hashPass))
                .userId(user.getId())
                .failAttempts(0)
                .build();

        userAuthRepository.save(userAuth);
    }

    public void updateFailAttempts(User user) {
        if (user == null || user.getId() == null) {
            return;
        }

        UserAuth userAuth = userAuthRepository.findDistinctFirstByUserId(user.getId());

        if (userAuth != null) {

            int totalFailAttempt = userAuth.getFailAttempts() + 1;

            userAuth.setFailAttempts(totalFailAttempt);
            userAuthRepository.save(userAuth);
            if (totalFailAttempt >= 3) {
                user.setStatus(UserStatus.LOCKED);
                userRepository.saveAndFlush(user);
            }
        }
    }
}
