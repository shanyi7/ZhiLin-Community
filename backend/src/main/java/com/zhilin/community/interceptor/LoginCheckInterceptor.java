package com.zhilin.community.interceptor;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.zhilin.community.pojo.Result;
import com.zhilin.community.security.AuthUser;
import com.zhilin.community.security.CurrentUserArgumentResolver;
import com.zhilin.community.security.TokenRevocationService;
import com.zhilin.community.service.PresenceService;
import com.zhilin.community.utils.JwtUtils;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;
import java.util.Set;
import java.util.regex.Pattern;

@Component
@Slf4j
@RequiredArgsConstructor
public class LoginCheckInterceptor implements HandlerInterceptor {

    private static final Set<String> ADMIN_ONLY_EXACT_PATHS = Set.of(
            "/user/accounts",
            "/user/info",
            "/comments/all"
    );

    private static final Set<String> PUBLIC_GET_EXACT_PATHS = Set.of(
            "/posts/hot",
            "/posts/all",
            "/posts/comments",
            "/comments/replies",
            "/notify/declare",
            "/topics",
            "/topics/hot"
    );

    private static final Pattern PUBLIC_POST_DETAIL_PATTERN = Pattern.compile("^/posts/\\d+$");
    private static final Pattern PUBLIC_TOPIC_DETAIL_PATTERN = Pattern.compile("^/topics/\\d+(/posts)?$");

    private final ObjectMapper objectMapper;
    private final TokenRevocationService tokenRevocationService;
    private final PresenceService presenceService;

    @Override
    public boolean preHandle(HttpServletRequest request,
                             HttpServletResponse response,
                             Object handler) throws Exception {
        if (HttpMethod.OPTIONS.matches(request.getMethod())) {
            return true;
        }

        String uri = request.getRequestURI();
        boolean isPublicRead = isPublicReadRequest(request.getMethod(), uri);

        String token = JwtUtils.extractRawToken(
                request.getHeader("Authorization"),
                request.getHeader("token")
        );

        if (!StringUtils.hasText(token)) {
            if (isPublicRead) {
                return true;
            }
            log.debug("未携带Token，拦截路径: {}", uri);
            writeJsonError(response, HttpServletResponse.SC_UNAUTHORIZED, "NOT_LOGIN");
            return false;
        }

        Claims claims;
        try {
            claims = JwtUtils.parseJWT(token);
        } catch (Exception e) {
            if (isPublicRead) {
                return true;
            }
            log.debug("Token解析失败，路径: {}, 原因: {}", uri, e.getMessage());
            writeJsonError(response, HttpServletResponse.SC_UNAUTHORIZED, "NOT_LOGIN");
            return false;
        }

        if (tokenRevocationService.isRevoked(token, claims)) {
            if (isPublicRead) {
                return true;
            }
            log.debug("Token已失效或已被吊销，路径: {}", uri);
            writeJsonError(response, HttpServletResponse.SC_UNAUTHORIZED, "NOT_LOGIN");
            return false;
        }

        Object idClaim = claims.get("id");
        Integer userId = idClaim instanceof Number num ? num.intValue() : Integer.valueOf(String.valueOf(idClaim));
        String chatNumber = claims.get("chat_number", String.class);
        String role = claims.get("role", String.class);

        if (isAdminOnlyPath(uri) && !"admin".equals(role)) {
            log.warn("非管理员尝试访问管理接口: {}, userId={}, role={}", uri, userId, role);
            writeJsonError(response, HttpServletResponse.SC_FORBIDDEN, "FORBIDDEN");
            return false;
        }

        AuthUser authUser = new AuthUser(userId, chatNumber, role != null ? role : "user");
        request.setAttribute(CurrentUserArgumentResolver.AUTH_USER_ATTR, authUser);
        request.setAttribute("currentUserId", userId);
        request.setAttribute("currentChatNumber", chatNumber);
        request.setAttribute("currentUserRole", authUser.role());

        // 普通用户在站内发起任意已认证业务请求时自动节流续期在线状态（跳过退出登录与在线状态接口本身）
        if (!authUser.isAdmin() && shouldTouchPresence(uri)) {
            presenceService.touchPresence(userId.longValue());
        }
        return true;
    }

    private boolean shouldTouchPresence(String uri) {
        return !"/logout".equals(uri) && !uri.startsWith("/presence/");
    }

    private boolean isPublicReadRequest(String method, String uri) {
        if (!HttpMethod.GET.matches(method)) {
            return false;
        }
        return PUBLIC_GET_EXACT_PATHS.contains(uri)
                || PUBLIC_POST_DETAIL_PATTERN.matcher(uri).matches()
                || PUBLIC_TOPIC_DETAIL_PATTERN.matcher(uri).matches();
    }

    private boolean isAdminOnlyPath(String uri) {
        return ADMIN_ONLY_EXACT_PATHS.contains(uri) || uri.startsWith("/admin/");
    }

    private void writeJsonError(HttpServletResponse response, int status, String message) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(objectMapper.writeValueAsString(Result.error(message)));
    }
}
