package com.example.config;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Profile("!dev")
@Service

public class CloudProfile implements TestProfile {
    @Override
    public String getProfile() {
        return "Cloud profile";
    }
}
