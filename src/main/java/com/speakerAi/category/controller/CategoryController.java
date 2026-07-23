package com.speakerAi.category.controller;

import com.speakerAi.category.dto.CategoryResponse;
import com.speakerAi.category.service.CategoryQueryService;
import com.speakerAi.common.response.ErrorResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/categories")
@RequiredArgsConstructor
@Tag(name = "Learning categories", description = "Active catalog categories filtered by domain")
@SecurityRequirement(name = "bearerAuth")
public class CategoryController {

    private final CategoryQueryService service;

    @GetMapping
    @Operation(summary = "List active categories in a learning domain", description = "Returns an unpaginated ordered list for the initial catalog foundation.")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Ordered active categories; an unknown domain has an empty result",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = CategoryResponse.class)))
            ),
            @ApiResponse(responseCode = "400", description = "Missing or malformed domainId", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "The existing security configuration requires authentication for this path")
    })
    public List<CategoryResponse> findAll(
            @Parameter(description = "Learning-domain identifier", required = true, schema = @Schema(type = "string", format = "uuid"))
            @RequestParam UUID domainId
    ) {
        return service.findActiveCategories(domainId);
    }
}
