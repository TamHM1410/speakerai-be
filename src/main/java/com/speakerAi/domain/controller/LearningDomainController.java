package com.speakerAi.domain.controller;

import com.speakerAi.domain.dto.LearningDomainResponse;
import com.speakerAi.domain.service.LearningDomainQueryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/domains")
@RequiredArgsConstructor
@Tag(name = "Learning domains", description = "Active top-level learning catalog domains")
@SecurityRequirement(name = "bearerAuth")
public class LearningDomainController {

    private final LearningDomainQueryService service;

    @GetMapping
    @Operation(summary = "List active learning domains", description = "Returns an unpaginated ordered list for the initial catalog foundation.")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Ordered active domains",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = LearningDomainResponse.class)))
            ),
            @ApiResponse(responseCode = "403", description = "The existing security configuration requires authentication for this path")
    })
    public List<LearningDomainResponse> findAll() {
        return service.findActiveDomains();
    }
}
