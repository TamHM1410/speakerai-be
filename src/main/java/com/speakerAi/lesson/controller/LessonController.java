package com.speakerAi.lesson.controller;

import com.speakerAi.lesson.dto.LessonDetailResponse;
import com.speakerAi.lesson.service.LessonQueryService;
import com.speakerAi.common.response.ErrorResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/lessons")
@RequiredArgsConstructor
@Tag(name = "Lessons", description = "Lesson detail with safe learner-visible activity content")
@SecurityRequirement(name = "bearerAuth")
public class LessonController {

    private final LessonQueryService service;

    @GetMapping("/{lessonId}")
    @Operation(summary = "Get an active lesson", description = "Returns ordered activities without correct answers, evaluator configuration or model-only instructions.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lesson detail", content = @Content(schema = @Schema(implementation = LessonDetailResponse.class))),
            @ApiResponse(responseCode = "400", description = "Malformed lesson identifier", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "The existing security configuration requires authentication for this path"),
            @ApiResponse(responseCode = "404", description = "Active lesson not found", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public LessonDetailResponse findOne(
            @Parameter(description = "Lesson identifier", required = true, schema = @Schema(type = "string", format = "uuid"))
            @PathVariable UUID lessonId
    ) {
        return service.findOne(lessonId);
    }
}
