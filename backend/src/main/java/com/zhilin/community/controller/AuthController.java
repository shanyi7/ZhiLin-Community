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
    public static final String BIND_VERIFIED_PREFIX = "bind:verified:";
    private static final java.util.regex.Pattern EMAIL_PATTERN =
            java.util.regex.Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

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
        String account = request.getAccount().trim();
        if ("sms".equals(request.getType()) || "phone".equals(request.getType())) {
            throw new BusinessException("UNSUPPORTED", "暂未开启短信验证服务");
        }
        if (!"email".equals(request.getType())) {
            throw new IllegalArgumentException("不支持的验证方式");
        }
        if (!EMAIL_PATTERN.matcher(account).matches()) {
            throw new BusinessException("INVALID_EMAIL", "请输入有效的邮箱地址");
        }

        String limitKey = "limit:" + account;
        if (redisUtils.hasKey(limitKey)) {
            throw new BusinessException("BUSY", "请求过于频繁，请60秒后再试");
        }

        String title = "RESET_PASSWORD".equals(request.getKind()) ? "密码重置验证码" : "账号安全绑定验证码";
        String code = captchaService.generateCode();
        emailService.sendCaptchaEmail(account, code, title);
        captchaService.storeCode(account, code);
        redisUtils.set(limitKey, "1", 60, TimeUnit.SECONDS);
        return Result.success("验证码已成功发送");
    }

    @PostMapping("/verify-code")
    public Result verifyCode(@RequestBody VerifyRequest request) {
        if (request == null || !StringUtils.hasText(request.getAccount()) || !StringUtils.hasText(request.getCode())) {
            return Result.error("验证码和账号不能为空");
        }
        String account = request.getAccount().trim();
        Object storedCode = redisUtils.get(CAPTCHA_PREFIX + account);
        if (storedCode == null) {
            return Result.error("验证码已过期");
        }
        if (!captchaService.verifyCode(account, request.getCode().trim())) {
            return Result.error("验证码错误");
        }

        // 若该邮箱已绑定账号，签发一次性短期重置密码凭证；若未绑定，记录10分钟已核验凭据供邮箱绑定使用
        Map<String, Object> payload = new HashMap<>();
        String boundChatNumber = userService.getChatNumberByEmail(account);
        if (StringUtils.hasText(boundChatNumber)) {
            String resetToken = UUID.randomUUID().toString().replace("-", "");
            redisUtils.set(RESET_TOKEN_PREFIX + resetToken, boundChatNumber, 600, TimeUnit.SECONDS);
            payload.put("resetToken", resetToken);
            payload.put("chatNumber", boundChatNumber);
        } else {
            String bindToken = UUID.randomUUID().toString().replace("-", "");
            redisUtils.set(BIND_VERIFIED_PREFIX + account, bindToken, 600, TimeUnit.SECONDS);
            payload.put("bindToken", bindToken);
        }
        return Result.success(payload);
    }
}
