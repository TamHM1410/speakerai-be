package com.speakerAi.security;

import com.speakerAi.auth.entity.AuthSession;
import com.speakerAi.auth.repository.AuthSessionRepository;
import com.speakerAi.auth.repository.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

import static com.speakerAi.utils.StringUtils.*;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final String[] PUBLIC_PATH_PREFIXES = {
            "/swagger-ui", "/v3/api-docs", "/swagger-resources", "/webjars",
            "/auth", "/test", "/api/translate", "/api/speech", "/api/theory"
    };

    private final JwtService jwtService;
    private final CustomUserDetailsService userDetailsService;
    private final UserRepository userRepository;
    private final AuthSessionRepository authSessionRepository;

    public JwtAuthenticationFilter(JwtService jwtService, CustomUserDetailsService userDetailsService, UserRepository userRepository, AuthSessionRepository authSessionRepository) {
        this.jwtService = jwtService;
        this.userDetailsService = userDetailsService;
        this.userRepository = userRepository;
        this.authSessionRepository = authSessionRepository;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) return true;
        String path = request.getRequestURI().substring(request.getContextPath().length());
        if ("GET".equalsIgnoreCase(request.getMethod())) {
            if (path.equals("/api/v1/courses") || path.startsWith("/api/v1/courses/")
                    || path.equals("/api/v1/roadmaps") || path.startsWith("/api/v1/roadmaps/")) return true;
            for (String prefix : PUBLIC_PATH_PREFIXES) {
                if (path.equals(prefix) || path.startsWith(prefix + "/") || path.equals(prefix + ".html")) return true;
            }
        }
        return path.startsWith("/auth/") || path.startsWith("/test/");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String header = request.getHeader("Authorization");

        if (header != null && header.startsWith("Bearer ")) {
            String token = header.substring(7);
            String username = jwtService.extractUsernameFromAccessToken(token);
            UUID sessionId = jwtService.extractSessionIdFromAccess(token);

//            if (sessionId == null) {
//                throw new IllegalAccessError("Not have session");
//            }

            AuthSession authSession = authSessionRepository.findDistinctFirstById(sessionId);

//            if (authSession == null) {
//                throw new IllegalAccessError("Not have session");
//            }
//
//            if (authSession.getStatus() != UserSessionStatus.ACTIVE) {
//                throw new IllegalAccessError("Not have session");
//            }
            String reqDevice = resolveDeviceType(request);

//            if (reqDevice == null || reqDevice!=null&&!reqDevice.equals(authSession.getDeviceType())) {
//                throw new IllegalAccessError("Not have session");
//            }
            String reqAgent = truncate(request.getHeader("User-Agent"), 500);

//            if (reqAgent == null || !reqAgent.equals(authSession.getUserAgent())) {
//                throw new IllegalAccessError("Not have session");
//            }

            String oldIpAddress = authSession.getIpAddress();
            String reqIpAddress = resolveIpAddress(request);

            authSession.setIpAddress(reqIpAddress);
            authSession.setLastUsedIpAddress(oldIpAddress);
            authSessionRepository.save(authSession);


            if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                UserDetails userDetails = userDetailsService.loadUserByUsernameAndSessionId(username, sessionId);
                var user = userRepository.findByUsername(username).orElse(null);

                if (user != null && jwtService.isAccessTokenValid(token, user)) {
                    var authentication = new UsernamePasswordAuthenticationToken(
                            userDetails,
                            null,
                            userDetails.getAuthorities());
                    authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                }
            }
        }

        filterChain.doFilter(request, response);
    }
}
