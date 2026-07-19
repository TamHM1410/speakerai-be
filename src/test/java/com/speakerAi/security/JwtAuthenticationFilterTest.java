package com.speakerAi.security;

import com.speakerAi.auth.repository.AuthSessionRepository;
import com.speakerAi.auth.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

class JwtAuthenticationFilterTest {
    @Test
    void bypassesJwtParsingForOpenApiEvenWhenBrowserHasAnInvalidToken() throws Exception {
        var jwt = mock(JwtService.class);
        var users = mock(CustomUserDetailsService.class);
        var userRepository = mock(UserRepository.class);
        var sessions = mock(AuthSessionRepository.class);
        var filter = new JwtAuthenticationFilter(jwt, users, userRepository, sessions);
        var request = new MockHttpServletRequest("GET", "/v3/api-docs");
        request.addHeader("Authorization", "Bearer stale-token-from-swagger-ui");
        var response = new MockHttpServletResponse();
        boolean[] invoked = {false};

        filter.doFilter(request, response, (req, res) -> invoked[0] = true);

        assertTrue(invoked[0]);
        verifyNoInteractions(jwt, users, userRepository, sessions);
    }
}
