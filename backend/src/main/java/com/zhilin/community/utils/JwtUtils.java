package com.zhilin.community.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Map;
import java.util.UUID;

@Component
public class JwtUtils {

    private static final String DEFAULT_SECRET = "ZhiLinCommunityLocalDevSecretKeyChangeMeInProd2025!";
    private static volatile SecretKey signingKey = Keys.hmacShaKeyFor(DEFAULT_SECRET.getBytes(StandardCharsets.UTF_8));
    private static volatile long expireMs = 43200000L;

    @Value("${app.jwt.secret:" + DEFAULT_SECRET + "}")
    private String configuredSecret;

    @Value("${app.jwt.expiration-ms:43200000}")
    private long configuredExpireMs;

    @PostConstruct
    public void init() {
        byte[] keyBytes = configuredSecret.getBytes(StandardCharsets.UTF_8);
        if (keyBytes.length < 32) {
            throw new IllegalStateException("app.jwt.secret must be at least 32 bytes for HS256");
        }
        signingKey = Keys.hmacShaKeyFor(keyBytes);
        expireMs = configuredExpireMs;
    }

    public static String generateJwt(Map<String, Object> claims) {
        long now = System.currentTimeMillis();
        return Jwts.builder()
                .setId(UUID.randomUUID().toString())
                .addClaims(claims)
                .setIssuedAt(new Date(now))
                .setExpiration(new Date(now + expireMs))
                .signWith(signingKey, SignatureAlgorithm.HS256)
                .compact();
    }

    public static Claims parseJWT(String jwt) {
        return Jwts.parserBuilder()
                .setSigningKey(signingKey)
                .build()
                .parseClaimsJws(jwt)
                .getBody();
    }

    public static String extractRawToken(String authorizationHeader, String legacyTokenHeader) {
        if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
            return authorizationHeader.substring(7).trim();
        }
        if (legacyTokenHeader != null && !legacyTokenHeader.isBlank()) {
            return legacyTokenHeader.trim();
        }
        return null;
    }
}
