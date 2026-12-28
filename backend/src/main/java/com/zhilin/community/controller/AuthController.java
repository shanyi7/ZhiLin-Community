package com.zhilin.community.controller;

import com.zhilin.community.exception.BusinessException;
import com.zhilin.community.pojo.Result;
import com.zhilin.community.pojo.database.Information;
import com.zhilin.community.pojo.database.User;
import com.zhilin.community.pojo.reset.ChatNumberEmail;
import com.zhilin.community.pojo.reset.CodeRequest;
import com.zhilin.community.pojo.reset.VerifyRequest;
import com.zhilin.community.service.CaptchaService;
import com.zhilin.community.service.EmailService;
import com.zhilin.community.service.UserService;
import com.zhilin.community.utils.RedisUtils;
import jakarta.mail.MessagingException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Slf4j
@RestController
@RequiredArgsConstructor
public class AuthController {
    private static final String CAPTCHA_PREFIX = "captcha:";
    public static final String RESET_TOKEN_PREFIX = "reset:token:";

    private final UserService userService;
    private final CaptchaService captchaService;
    private final EmailService emailService;
    private final RedisUtils redisUtils;

    @PostMapping("/verify-email-chatNumber")
    public Result verifyChatNumberEmail(@RequestBody ChatNumberEmail chatNumberEmail) {
        String chatNumber = chatNumberEmail.getChatNumber();
        String email = chatNumberEmail.getAccount();
        User user = userService.getUserByChatNumber(chatNumber);
        if (user == null) {
            return Result.error("社区账号不存在");
        }

        Information information = userService.getInformationByUserId(user.getUserId());
        if (information == null || !StringUtils.hasText(information.getEmail()) || !information.getEmail().equals(email)) {
            return Result.error("社区账号与邮箱未绑定！");
        }
        log.info("账号与邮箱校验通过, chatNumber: {}, email: {}", chatNumber, email);
        return Result.success("账号与邮箱均无误");
    }

    @GetMapping("/verify/bindable")
    public Result verifyBindable(@RequestParam String email) {
        boolean isBindable = userService.getChatNumberByEmail(email) == null;
        return isBindable ? Result.success("邮箱可用") : Result.error("该邮箱不可用，已经被其他社区账号绑定！");
    }

    @PostMapping("/send-code")
    public Result sendVerificationCode(@RequestBody CodeRequest request) throws MessagingException {
        if (request == null || !StringUtils.hasText(request.getAccount())) {
            throw new BusinessException("INVALID_PARAM", "接收账号不能为空");
        }
        String limitKey = "limit:" + request.getAccount();
        if (redisUtils.hasKey(limitKey)) {
            throw new BusinessException("BUSY", "请求过于频繁，请60秒后再试");
        }

        String title = "RESET_PASSWORD".equals(request.getKind()) ? "密码重置验证码" : "账号安全绑定验证码";
        String code = captchaService.generateCode();
        captchaService.storeCode(request.getAccount(), code);

        if ("email".equals(request.getType())) {
            emailService.sendCaptchaEmail(request.getAccount(), code, title);
        } else if ("sms".equals(request.getType())) {
            throw new BusinessException("UNSUPPORTED", "暂未开启短信验证服务");
        } else {
            throw new IllegalArgumentException("不支持的验证方式");
        }

        redisUtils.set(limitKey, "1", 60, TimeUnit.SECONDS);
        return Result.success("验证码已成功发送");
    }

    @PostMapping("/verify-code")
    public Result verifyCode(@RequestBody VerifyRequest request) {
        if (request == null || !StringUtils.hasText(request.getAccount()) || !StringUtils.hasText(request.getCode())) {
            return Result.error("验证码和账号不能为空");
        }
        String storedCode = (String) redisUtils.get(CAPTCHA_PREFIX + request.getAccount());
        if (storedCode == null) {
            return Result.error("验证码已过期");
        }
        if (!captchaService.verifyCode(request.getAccount(), request.getCode())) {
            return Result.error("验证码错误");
        }

        // 若该邮箱已绑定账号，签发一次性短期重置密码凭证（10分钟有效）
        Map<String, Object> payload = new HashMap<>();
        String boundChatNumber = userService.getChatNumberByEmail(request.getAccount());
        if (StringUtils.hasText(boundChatNumber)) {
            String resetToken = UUID.randomUUID().toString().replace("-", "");
            redisUtils.set(RESET_TOKEN_PREFIX + resetToken, boundChatNumber, 600, TimeUnit.SECONDS);
            payload.put("resetToken", resetToken);
            payload.put("chatNumber", boundChatNumber);
        }
        return Result.success(payload);
    }
}
