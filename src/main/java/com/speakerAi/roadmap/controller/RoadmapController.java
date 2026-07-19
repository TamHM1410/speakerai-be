package com.speakerAi.roadmap.controller;

import com.speakerAi.roadmap.dto.RoadmapResponse;
import com.speakerAi.roadmap.service.RoadmapService;
import com.speakerAi.security.CustomUserDetail;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/roadmaps")
@Tag(name = "Roadmaps")
public class RoadmapController {
    private final RoadmapService service;

    public RoadmapController(RoadmapService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "List published roadmaps")
    public List<RoadmapResponse> list() { return service.list(); }

    @GetMapping("/{roadmapId}")
    @Operation(summary = "Read a published roadmap")
    public RoadmapResponse detail(@PathVariable UUID roadmapId, @AuthenticationPrincipal CustomUserDetail user) {
        return service.detail(roadmapId, user == null ? null : user.getUserId());
    }

    @PostMapping("/{roadmapId}/start")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Start a roadmap")
    public RoadmapResponse start(@PathVariable UUID roadmapId, @AuthenticationPrincipal CustomUserDetail user) {
        return service.start(roadmapId, user.getUserId());
    }
}
