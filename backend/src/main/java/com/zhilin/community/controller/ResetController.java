package com.zhilin.community.controller;

import com.zhilin.community.pojo.Result;
import com.zhilin.community.pojo.database.User;
import com.zhilin.community.pojo.reset.ResetRequest;
import com.zhilin.community.pojo.user.ChangePasswordRequest;
import com.zhilin.community.security.AuthUser;
import com.zhilin.community.security.CurrentUser;
import com.zhilin.community.security.TokenRevocationService;
import com.zhilin.community.service.UserService;
import com.zhilin.community.utils.RedisUtils;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class ResetController {

    private final UserService userService;
    private final RedisUtils redisUtils;
    private final PasswordEncoder passwordEncoder;
    private final TokenRevocationService tokenRevocationService;

    @PostMapping("/reset-password")
    public Result resetPassword(@RequestBody ResetRequest resetRequest) {
        if (resetRequest == null
                || !StringUtils.hasText(resetRequest.getChatNumber())
                || !StringUtils.hasText(resetRequest.getPasswordHash())
                || !StringUtils.hasText(resetRequest.getResetToken())) {
            return Result.error("重置凭证无效，请先完成邮箱验证码核验");
        }

        String chatNumber = resetRequest.getChatNumber().trim();
        String tokenKey = AuthController.RESET_TOKEN_PREFIX + resetRequest.getResetToken().trim();
        Object authorizedChatNumber = redisUtils.get(tokenKey);
        if (authorizedChatNumber == null || !chatNumber.equals(authorizedChatNumber.toString())) {
            return Result.error("重置凭证已过期或与账号不匹配，请重新验证");
        }

        String rawPassword = resetRequest.getPasswordHash();
        if (rawPassword.length() < 8 || rawPassword.length() > 20) {
            return Result.error("新密码长度需在8-20位之间");
        }

        ResetRequest encodedRequest = new ResetRequest();
        encodedRequest.setChatNumber(chatNumber);
        encodedRequest.setPasswordHash(passwordEncoder.encode(rawPassword));

        boolean res = userService.updatePassword(encodedRequest);
        if (res) {
            redisUtils.delete(tokenKey);
            User user = userService.getUserByChatNumber(chatNumber);
            if (user != null) {
                tokenRevocationService.revokeAllUserTokens(user.getUserId());
            }
            return Result.success("重置密码成功");
        }
        return Result.error("重置密码失败，请稍后重试");
    }

    @PutMapping("/user/change-password")
    public Result changePassword(@CurrentUser AuthUser currentUser,
                                 @Valid @RequestBody ChangePasswordRequest request) {
        User user = userService.getUserByID(currentUser.userId());
        if (user == null) {
            return Result.error("账号不存在");
        }
        if (!passwordEncoder.matches(request.getOldPassword(), user.getPasswordHash())) {
            return Result.error("当前密码不正确");
        }
        if (passwordEncoder.matches(request.getNewPassword(), user.getPasswordHash())) {
            return Result.error("新密码不能与当前密码相同");
        }

        ResetRequest encodedRequest = new ResetRequest();
        encodedRequest.setChatNumber(user.getChatNumber());
        encodedRequest.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        boolean updated = userService.updatePassword(encodedRequest);
        if (!updated) {
            return Result.error("修改密码失败，请稍后重试");
        }
        tokenRevocationService.revokeAllUserTokens(currentUser.userId());
        return Result.success("密码修改成功，请使用新密码重新登录");
    }
}
