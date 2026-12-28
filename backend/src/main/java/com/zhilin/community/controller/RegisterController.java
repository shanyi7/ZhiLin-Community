package com.zhilin.community.controller;

import com.zhilin.community.pojo.Result;
import com.zhilin.community.pojo.database.User;
import com.zhilin.community.pojo.register.RegisterForm;
import jakarta.validation.Valid;
import com.zhilin.community.service.RegistrationService;
import com.zhilin.community.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@Slf4j
@RestController
@RequiredArgsConstructor
public class RegisterController {

    private final RegistrationService registrationService;
    private final UserService userService;

    @PostMapping("/user/register")
    public Result register(@Valid @RequestBody RegisterForm form) {
        User registeredUser = registrationService.registerUser(form);
        registeredUser.setPasswordHash(null);
        return Result.success(registeredUser);
    }

    @PostMapping("/user/check-phone")
    public Result checkPhone(@RequestBody Map<String, String> request) {
        String phoneNumber = request.get("phoneNumber");
        boolean isExisted = userService.checkPhoneExists(phoneNumber);
        log.debug("手机号核验操作, 是否已注册: {}", isExisted);
        return isExisted ? Result.error("手机号已被注册") : Result.success("手机号可用");
    }

    @PostMapping("/user/check-email")
    public Result checkEmail(@RequestBody Map<String, String> request) {
        String email = request.get("email");
        boolean isExisted = Boolean.TRUE.equals(userService.checkEmail(email));
        log.debug("邮箱核验操作, 是否已注册: {}", isExisted);
        return isExisted ? Result.error("邮箱已被注册") : Result.success("邮箱可用");
    }
}
