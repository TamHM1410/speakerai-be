package com.speakerAi.security;

import com.speakerAi.config.JwtProperties;
import com.speakerAi.user.entity.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.UUID;

@Service
public class JwtService {

    private final JwtProperties jwtProperties;

    private final SecretKey accessSecretKey;
    private final SecretKey refreshSecretKey;

    public JwtService(JwtProperties jwtProperties) {
        this.jwtProperties = jwtProperties;

        this.accessSecretKey = Keys.hmacShaKeyFor(
                jwtProperties.access().secret().getBytes(StandardCharsets.UTF_8));

        this.refreshSecretKey = Keys.hmacShaKeyFor(
                jwtProperties.refresh().secret().getBytes(StandardCharsets.UTF_8));
    }

    public UUID extractSessionIdFromAccess(String token) {
        return UUID.fromString(
                extractAccessClaims(token).get("sessionId", String.class)
        );
    }

    public UUID extractSessionIdFromRefresh(String token) {
        return UUID.fromString(
                extractRefreshClaims(token).get("sessionId", String.class)
        );
    }

    /**
     * Access Token
     */
    public String generateAccessToken(User user, UUID sessionId) {
        return Jwts.builder()
                .subject(user.getUsername())
                .issuedAt(new Date())
                .expiration(new Date(
                        System.currentTimeMillis()
                                + jwtProperties.access().expiration()))
                .signWith(accessSecretKey)
                .claim("sessionId", sessionId)
                .compact();
    }

    /**
     * Refresh Token
     */
    public String generateRefreshToken(User user, UUID sessionId) {
        return Jwts.builder()
                .subject(user.getUsername())
                .issuedAt(new Date())
                .expiration(new Date(
                        System.currentTimeMillis()
                                + jwtProperties.refresh().expiration()))
                .signWith(refreshSecretKey)
                .claim("sessionId", sessionId)
                .compact();
    }

    /**
     * Access Token
     */
    public String extractUsernameFromAccessToken(String token) {
        return extractAccessClaims(token).getSubject();
    }


    /**
     * Refresh Token
     */
    public String extractUsernameFromRefreshToken(String token) {
        return extractRefreshClaims(token).getSubject();
    }

    public boolean isAccessTokenValid(String token, User user) {
        return extractUsernameFromAccessToken(token).equals(user.getUsername())
                && !isAccessTokenExpired(token);
    }

    public boolean isRefreshTokenValid(String token, User user) {
        return extractUsernameFromRefreshToken(token).equals(user.getUsername())
                && !isRefreshTokenExpired(token);
    }

    private boolean isAccessTokenExpired(String token) {
        return extractAccessClaims(token)
                .getExpiration()
                .before(new Date());
    }

    private boolean isRefreshTokenExpired(String token) {
        return extractRefreshClaims(token)
                .getExpiration()
                .before(new Date());
    }

    private Claims extractAccessClaims(String token) {
        return Jwts.parser()
                .verifyWith(accessSecretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    private Claims extractRefreshClaims(String token) {
        return Jwts.parser()
                .verifyWith(refreshSecretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }


}
