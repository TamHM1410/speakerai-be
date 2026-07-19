package com.speakerAi.admin.controller;

import com.speakerAi.admin.dto.AdminContentRequest;
import com.speakerAi.admin.dto.StatusUpdateRequest;
import com.speakerAi.admin.service.AdminContentService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/admin")
@PreAuthorize("hasAnyAuthority('ADMIN','SYSADMIN')")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Admin content")
public class AdminContentController {
    private final AdminContentService service;
    public AdminContentController(AdminContentService service){this.service=service;}
    @PostMapping("/domains") public Map<String,UUID> domain(@Valid @RequestBody AdminContentRequest r){return id(service.createDomain(r));}
    @PostMapping("/categories") public Map<String,UUID> category(@Valid @RequestBody AdminContentRequest r){return id(service.createCategory(r));}
    @PostMapping("/courses") public Map<String,UUID> course(@Valid @RequestBody AdminContentRequest r){return id(service.createCourse(r));}
    @PostMapping("/modules") public Map<String,UUID> module(@Valid @RequestBody AdminContentRequest r){return id(service.createModule(r));}
    @PostMapping("/lessons") public Map<String,UUID> lesson(@Valid @RequestBody AdminContentRequest r){return id(service.createLesson(r));}
    @PostMapping("/activities") public Map<String,UUID> activity(@Valid @RequestBody AdminContentRequest r){return id(service.createActivity(r));}
    @PatchMapping("/courses/{courseId}/status") public void status(@PathVariable UUID courseId,@Valid @RequestBody StatusUpdateRequest r){service.updateCourseStatus(courseId,r.getStatus());}
    private Map<String,UUID> id(UUID id){return Map.of("id",id);}
}
