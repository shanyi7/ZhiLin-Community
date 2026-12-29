package com.zhilin.community.controller;

import com.zhilin.community.pojo.Result;
import com.zhilin.community.pojo.login.LoginForm;
import com.zhilin.community.security.AuthUser;
import com.zhilin.community.security.CurrentUser;
import com.zhilin.community.security.TokenRevocationService;
import com.zhilin.community.service.LoginService;
import com.zhilin.community.service.PresenceService;
import com.zhilin.community.utils.JwtUtils;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequiredArgsConstructor
public class LoginController {
    private static final String CAPTCHA_PREFIX = "captcha:";

    private final LoginService loginService;
    private final RedisTemplate<String, String> redisTemplate;
    private final TokenRevocationService tokenRevocationService;
    private final PresenceService presenceService;

    @PostMapping("/login")
    public Result login(@Valid @RequestBody LoginForm form, HttpServletRequest request) {
        if (!StringUtils.hasText(form.getCaptcha())) {
            return Result.error("请输入验证码");
        }

        String sessionId = request.getSession().getId();
        String captchaKey = CAPTCHA_PREFIX + sessionId;
        String storedCode = redisTemplate.opsForValue().get(captchaKey);
        // 无论校验是否通过，图形验证码一次性作废，防止3分钟窗口内暴力枚举
        redisTemplate.delete(captchaKey);
        if (!StringUtils.hasText(storedCode) || !form.getCaptcha().trim().equalsIgnoreCase(storedCode)) {
            return Result.error("验证码错误或已失效，请点击刷新后重试");
        }

        return loginService.validateLogin(form.getAccount().trim(), form.getPassword());
    }

    @PostMapping("/admin")
    public Result adminLogin(@Valid @RequestBody LoginForm form) {
        return loginService.validateAdminLogin(form.getAccount().trim(), form.getPassword());
    }

    @PostMapping("/logout")
    public Result logout(@CurrentUser AuthUser currentUser, HttpServletRequest request) {
        String rawToken = JwtUtils.extractRawToken(
                request.getHeader("Authorization"),
                request.getHeader("token")
        );
        if (StringUtils.hasText(rawToken)) {
            try {
                Claims claims = JwtUtils.parseJWT(rawToken);
                tokenRevocationService.revokeToken(rawToken, claims);
            } catch (Exception ignored) {
            }
        }
        presenceService.updatePresence(currentUser.userId().longValue(), false);
        return Result.success("已安全退出");
    }
}
