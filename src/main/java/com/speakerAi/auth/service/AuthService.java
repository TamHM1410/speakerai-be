package com.speakerAi.auth.service;

import com.speakerAi.auth.dto.request.LoginRequest;
import com.speakerAi.auth.dto.request.RegisterRequest;
import com.speakerAi.auth.dto.response.AuthResponse;
import com.speakerAi.auth.entity.AuthSession;
import com.speakerAi.auth.repository.AuthSessionRepository;
import com.speakerAi.auth.repository.UserRepository;
import com.speakerAi.common.constant.SystemRole;
import com.speakerAi.common.constant.UserSessionStatus;
import com.speakerAi.common.constant.UserStatus;
import com.speakerAi.security.CustomUserDetail;
import com.speakerAi.security.JwtService;
import com.speakerAi.user.entity.User;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseCookie;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.UUID;

import static com.speakerAi.utils.StringUtils.*;


@Service

public class AuthService {

    private final UserRepository userRepository;
    private final AuthSessionRepository authSessionRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final UserAuthService userAuthService;

    public AuthService(
            UserRepository userRepository,
            AuthSessionRepository authSessionRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            AuthenticationManager authenticationManager, UserAuthService userAuthService) {
        this.userRepository = userRepository;
        this.authSessionRepository = authSessionRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
        this.userAuthService = userAuthService;
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public AuthResponse register(RegisterRequest request) {
        String email = request.email().toLowerCase();
        String username = request.username().trim();

        if (userRepository.existsByEmailOrUsername(email, username)) {
            throw new IllegalArgumentException("Email or username already exists");
        }

        User user = User.builder()
                .username(username)
                .email(email)
                .firstName(request.firstName())
                .middleName(request.middleName())
                .lastName(request.lastName())
                .status(UserStatus.ACTIVE)
                .password(passwordEncoder.encode(request.password()))
                .fullName(request.fullName())
                .role(SystemRole.USER)
                .build();


        User savedUser = userRepository.saveAndFlush(user);

        userAuthService.createUserAuth(savedUser);

        return AuthResponse.builder()
                .username(savedUser.getUsername())
                .dob(savedUser.getDob())
                .role(savedUser.getRole())
                .build();
    }

    public void createRefreshTokenCookie(String refreshToken) {
        ResponseCookie.from("refresh_token", refreshToken)
                .httpOnly(true)
                .secure(false)          // true khi dùng HTTPS
                .path("/api/auth/refresh")
                .maxAge(Duration.ofDays(7))
                .sameSite("Strict")
                .build();
    }

    public void createAuthSession(User user, HttpServletRequest httpRequest, String refreshToken, UUID sessionId) {

        authSessionRepository.save(AuthSession.builder()
                .user(user)
                .id(sessionId)
                .status(UserSessionStatus.ACTIVE)
                .refreshTokenHash(hashToken(refreshToken))
                .ipAddress(resolveIpAddress(httpRequest))
                .deviceType(resolveDeviceType(httpRequest))
                .userAgent(truncate(httpRequest.getHeader("User-Agent"), 500))
                .expiresAt(LocalDateTime.now().plusSeconds(3600))
                .lastUsedAt(LocalDateTime.now())
                .build());
    }


    public AuthResponse login(LoginRequest request, HttpServletRequest httpRequest) {

        User user = userRepository.findByUsername(request.username()).orElseThrow(() -> new IllegalArgumentException("Invalid credentials"));

        if (user.getStatus() != UserStatus.ACTIVE) {
            throw new IllegalArgumentException("Your account has been locked,Please contact with  XXX");
        }

        boolean matchesPassword = passwordEncoder.matches(request.password(), user.getPassword());

        if (!matchesPassword) {
            userAuthService.updateFailAttempts(user);
            throw new IllegalArgumentException("Wrong password");
        }

        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.username(), request.password()));
        UUID sessionId = UUID.randomUUID();

        String accessToken = jwtService.generateAccessToken(user, sessionId);
        String refreshToken = jwtService.generateRefreshToken(user, sessionId);

        createAuthSession(user, httpRequest, refreshToken, sessionId);
        createRefreshTokenCookie(refreshToken);

        return AuthResponse.builder()
                .token(accessToken)
                .username(user.getUsername())
                .dob(user.getDob())
                .role(user.getRole())
                .build();
    }

    public void logOut() {
        CustomUserDetail userDetails =
                (CustomUserDetail) SecurityContextHolder
                        .getContext()
                        .getAuthentication()
                        .getPrincipal();

        UUID sessionId = userDetails.getSessionId();
        User user = userDetails.getUser();

        if (sessionId != null && user != null && user.getId() != null) {
            AuthSession authSession = authSessionRepository.findDistinctFirstByIdAndUserId(sessionId, user.getId());

            if (authSession != null) {
                authSession.setStatus(UserSessionStatus.LOGOUT);
                authSession.setRevokedAt(LocalDateTime.now());
                authSessionRepository.save(authSession);
            }

        }

    }


}
