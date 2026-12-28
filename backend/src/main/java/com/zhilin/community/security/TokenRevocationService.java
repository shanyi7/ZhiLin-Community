package com.zhilin.community.security;

import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Date;

@Slf4j
@Service
@RequiredArgsConstructor
public class TokenRevocationService {

    private static final String BLACKLIST_PREFIX = "auth:blacklist:";
    private static final String USER_MIN_IAT_PREFIX = "auth:user:min-iat:";
    private static final Duration DEFAULT_USER_REVOCATION_TTL = Duration.ofHours(13);

    private final RedisTemplate<String, Object> redisTemplate;

    public void revokeToken(String rawToken, Claims claims) {
        if (rawToken == null || rawToken.isBlank()) {
            return;
        }
        long ttlMs = 3600_000L;
        if (claims != null && claims.getExpiration() != null) {
            ttlMs = Math.max(1000L, claims.getExpiration().getTime() - System.currentTimeMillis());
        }
        String tokenHash = DigestUtils.md5DigestAsHex(rawToken.getBytes(StandardCharsets.UTF_8));
        redisTemplate.opsForValue().set(BLACKLIST_PREFIX + tokenHash, "1", Duration.ofMillis(ttlMs));
    }

    public void revokeAllUserTokens(Integer userId) {
        if (userId == null) {
            return;
        }
        // JWT iat has second precision; record current time truncated to seconds + 1s buffer?
        // Actually recording current epoch seconds ensures any token issued BEFORE now is rejected,
        // while a fresh login >= now + 1s (or exact ms check) works cleanly. Use epoch seconds!
        long nowSeconds = System.currentTimeMillis() / 1000L;
        redisTemplate.opsForValue().set(USER_MIN_IAT_PREFIX + userId, String.valueOf(nowSeconds), DEFAULT_USER_REVOCATION_TTL);
        log.info("已撤销用户 {} 的全部历史登录凭证", userId);
    }

    public boolean isRevoked(String rawToken, Claims claims) {
        if (rawToken == null || claims == null) {
            return true;
        }
        try {
            String tokenHash = DigestUtils.md5DigestAsHex(rawToken.getBytes(StandardCharsets.UTF_8));
            if (Boolean.TRUE.equals(redisTemplate.hasKey(BLACKLIST_PREFIX + tokenHash))) {
                return true;
            }
            Object idObj = claims.get("id");
            if (idObj != null) {
                Object minIatObj = redisTemplate.opsForValue().get(USER_MIN_IAT_PREFIX + idObj);
                if (minIatObj != null) {
                    long minIatSec = Long.parseLong(minIatObj.toString());
                    Date issuedAt = claims.getIssuedAt();
                    long tokenIatSec = issuedAt != null ? issuedAt.getTime() / 1000L : 0L;
                    if (tokenIatSec <= minIatSec) {
                        return true;
                    }
                }
            }
        } catch (Exception e) {
            log.warn("检查Token吊销状态时出现异常: {}", e.getMessage());
        }
        return false;
    }
}
