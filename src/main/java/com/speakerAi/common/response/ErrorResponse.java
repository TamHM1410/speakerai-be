package com.speakerAi.common.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;

import java.time.Instant;

@Getter
@Schema(description = "Common API error response")
public class ErrorResponse {

    @Schema(description = "Error time in ISO-8601 format", type = "string", format = "date-time", requiredMode = Schema.RequiredMode.REQUIRED)
    private final String timestamp;

    @Schema(example = "404", requiredMode = Schema.RequiredMode.REQUIRED)
    private final int status;

    @Schema(example = "Not Found", requiredMode = Schema.RequiredMode.REQUIRED)
    private final String error;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private final String message;

    @Schema(example = "/api/v1/lessons/00000000-0000-0000-0000-000000000000", requiredMode = Schema.RequiredMode.REQUIRED)
    private final String path;

    public ErrorResponse(Instant timestamp, int status, String error, String message, String path) {
        this.timestamp = timestamp.toString();
        this.status = status;
        this.error = error;
        this.message = message;
        this.path = path;
    }
}
