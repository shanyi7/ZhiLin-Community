package com.zhilin.community.controller;

import com.zhilin.community.pojo.Result;
import com.zhilin.community.pojo.login.LoginForm;
import com.zhilin.community.service.LoginService;
import jakarta.servlet.http.HttpServletRequest;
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

    @PostMapping("/login")
    public Result login(@RequestBody LoginForm form, HttpServletRequest request) {
        if (form == null || !StringUtils.hasText(form.getAccount()) || !StringUtils.hasText(form.getPassword())) {
            return Result.error("账号和密码不能为空");
        }
        if (!StringUtils.hasText(form.getCaptcha())) {
            return Result.error("请输入验证码");
        }

        String sessionId = request.getSession().getId();
        String captchaKey = CAPTCHA_PREFIX + sessionId;
        String storedCode = redisTemplate.opsForValue().get(captchaKey);
        if (!StringUtils.hasText(storedCode) || !form.getCaptcha().trim().equalsIgnoreCase(storedCode)) {
            return Result.error("验证码错误");
        }

        // 验证码一次性有效，核验通过后立即从 Redis 删除
        redisTemplate.delete(captchaKey);
        return loginService.validateLogin(form.getAccount().trim(), form.getPassword());
    }

    @PostMapping("/admin")
    public Result adminLogin(@RequestBody LoginForm form) {
        if (form == null || !StringUtils.hasText(form.getAccount()) || !StringUtils.hasText(form.getPassword())) {
            return Result.error("账号和密码不能为空");
        }
        return loginService.validateAdminLogin(form.getAccount().trim(), form.getPassword());
    }
}
