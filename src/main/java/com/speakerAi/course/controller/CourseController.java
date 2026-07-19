package com.speakerAi.course.controller;

import com.speakerAi.course.dto.*;
import com.speakerAi.course.service.CourseQueryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/v1/courses")
@Tag(name="Courses",description="Sprint 1 published English course catalog")
public class CourseController {
    private final CourseQueryService service;
    public CourseController(CourseQueryService service){this.service=service;}

    @GetMapping @Operation(summary="List published courses")
    public List<CourseSummaryResponse> findAll(){return service.findAll();}

    @GetMapping("/{courseId}") @Operation(summary="Get published course metadata")
    @ApiResponse(responseCode="404",description="Course not found")
    public CourseSummaryResponse findOne(@Parameter(required=true) @PathVariable UUID courseId){return service.findOne(courseId);}

    @GetMapping("/{courseId}/content") @Operation(summary="Read course content",description="Returns modules, lessons and activities without correct answers")
    @ApiResponse(responseCode="404",description="Course not found")
    public CourseContentResponse content(@Parameter(required=true) @PathVariable UUID courseId){return service.content(courseId);}
}
