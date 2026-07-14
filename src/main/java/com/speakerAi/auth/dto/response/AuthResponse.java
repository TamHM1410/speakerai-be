package com.speakerAi.auth.dto.response;

import com.speakerAi.common.constant.SystemRole;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AuthResponse {
    public final String token;
    public final String username;
    public final String dob;
    public final SystemRole role;
}
