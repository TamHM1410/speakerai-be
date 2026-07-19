package com.speakerAi.progress.controller;

import com.speakerAi.progress.dto.DashboardResponse;
import com.speakerAi.progress.service.ProgressService;
import com.speakerAi.security.CustomUserDetail;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/dashboard")
@Tag(name = "Dashboard")
@SecurityRequirement(name = "bearerAuth")
public class DashboardController {
    private final ProgressService service;

    public DashboardController(ProgressService service) { this.service = service; }

    @GetMapping("/me")
    public DashboardResponse mine(@AuthenticationPrincipal CustomUserDetail user) {
        return service.dashboard(user.getUserId());
    }
}
