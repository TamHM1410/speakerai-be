package com.speakerAi.auth.controller;

import com.speakerAi.auth.dto.request.LoginRequest;
import com.speakerAi.auth.dto.request.RegisterRequest;
import com.speakerAi.auth.dto.response.AuthResponse;
import com.speakerAi.auth.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest request) {

        Object res = authService.register(request);

        if (res == null) {
            ResponseEntity.badRequest();
        }

        return ResponseEntity.ok("Register successfully!!");
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request, HttpServletRequest httpRequest) {
        return ResponseEntity.ok(authService.login(request, httpRequest));
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout() {
        authService.logOut();
        return ResponseEntity.ok("Log out success!!");
    }

    @PostMapping("/refresh-token")
    public ResponseEntity<?> refreshToken(@CookieValue(name = "refreshToken") String refreshToken) {
        if (refreshToken == null) {
            throw new IllegalArgumentException("No refresh token found!!!");
        }
        return ResponseEntity.ok(null);
    }
}
