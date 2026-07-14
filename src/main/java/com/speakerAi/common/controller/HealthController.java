package com.speakerAi.common.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class HealthController {

    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health(Authentication authentication) {
        String email = authentication != null ? authentication.getName() : "anonymous";
        return ResponseEntity.ok(Map.of("status", "ok", "user", email));
    }
}
