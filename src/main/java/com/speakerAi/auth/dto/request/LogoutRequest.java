package com.speakerAi.auth.dto.request;

import lombok.Data;

import java.util.UUID;

@Data
public class LogoutRequest {
    private UUID userId;
}
