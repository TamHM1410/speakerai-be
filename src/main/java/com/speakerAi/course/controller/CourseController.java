package com.speakerAi.course.controller;

import com.speakerAi.course.dto.*;
import com.speakerAi.course.service.CourseQueryService;
import com.speakerAi.common.response.ErrorResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/v1/courses")
@Tag(name="Courses",description="Published generic learning course catalog")
public class CourseController {
    private final CourseQueryService service;
    public CourseController(CourseQueryService service){this.service=service;}

    @GetMapping
    @Operation(summary="List published courses", description = "Returns an unpaginated list to preserve the current frontend array contract.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Published courses ordered by name", content = @Content(array = @ArraySchema(schema = @Schema(implementation = CourseSummaryResponse.class))))
    })
    public List<CourseSummaryResponse> findAll(){return service.findAll();}

    @GetMapping("/{courseId}")
    @Operation(summary="Get published course metadata")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Published course metadata", content = @Content(schema = @Schema(implementation = CourseSummaryResponse.class))),
            @ApiResponse(responseCode = "400", description = "Malformed course identifier", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Published course not found", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public CourseSummaryResponse findOne(
            @Parameter(description = "Course identifier", required=true, schema = @Schema(type = "string", format = "uuid"))
            @PathVariable UUID courseId
    ){return service.findOne(courseId);}

    @GetMapping("/{courseId}/content")
    @Operation(summary="Read course content",description="Returns course metadata, ordered modules, available lessons and safe public activity content.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Published course curriculum", content = @Content(schema = @Schema(implementation = CourseContentResponse.class))),
            @ApiResponse(responseCode = "400", description = "Malformed course identifier", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Published course not found", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public CourseContentResponse content(
            @Parameter(description = "Course identifier", required=true, schema = @Schema(type = "string", format = "uuid"))
            @PathVariable UUID courseId
    ){return service.content(courseId);}
}
