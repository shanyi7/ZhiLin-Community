package com.zhilin.community.service;

import com.aventrix.jnanoid.jnanoid.NanoIdUtils;
import com.zhilin.community.exception.BusinessException;
import com.zhilin.community.pojo.database.Information;
import com.zhilin.community.pojo.database.User;
import com.zhilin.community.pojo.register.RegisterForm;
import com.zhilin.community.utils.PresetAssets;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.security.SecureRandom;
import java.time.Instant;

@Service
@Slf4j
@RequiredArgsConstructor
public class RegistrationService {
    private static final char[] DIGITS = "0123456789".toCharArray();
    private final UserService userService;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public User registerUser(RegisterForm form) {
        if (form == null || !StringUtils.hasText(form.getPassword())) {
            throw new BusinessException("INVALID_FORM", "注册信息不完整");
        }
        if (StringUtils.hasText(form.getPhoneNumber()) && userService.checkPhoneExists(form.getPhoneNumber())) {
            throw new BusinessException("DUPLICATE_PHONE", "手机号已被注册");
        }
        if (StringUtils.hasText(form.getEmail()) && Boolean.TRUE.equals(userService.checkEmail(form.getEmail()))) {
            throw new BusinessException("DUPLICATE_EMAIL", "邮箱已被注册");
        }

        User newUser = createBaseUser(form);
        try {
            // 使用数据库自增主键回填 userId，避免并发与空表冲突
            userService.registerUserInfo(newUser);
            Information userInfo = createUserProfile(newUser, form);
            userService.registerRelateInfo(userInfo);
            log.info("用户注册成功 - ID: {}, 社区账号: {}", newUser.getUserId(), newUser.getChatNumber());
            return newUser;
        } catch (DataIntegrityViolationException e) {
            log.error("数据完整性冲突 - 账号: {}", newUser.getChatNumber(), e);
            throw new BusinessException("CONFLICT", "用户信息冲突，请检查手机号或邮箱是否已注册");
        }
    }

    private User createBaseUser(RegisterForm form) {
        User user = new User();
        user.setChatNumber(generateNumericId());
        user.setPasswordHash(passwordEncoder.encode(form.getPassword()));
        user.setRegisterDate(Instant.now());
        user.setStatus("normal");
        user.setRole("user");
        return user;
    }

    private Information createUserProfile(User user, RegisterForm form) {
        Information info = new Information();
        info.setUserId(user);
        String tail = user.getChatNumber().length() >= 4
                ? user.getChatNumber().substring(user.getChatNumber().length() - 4)
                : user.getChatNumber();
        String nickname = StringUtils.hasText(form.getNickname())
                ? form.getNickname().trim()
                : "知趣新友-" + tail;
        info.setNickname(nickname);
        // 新注册用户从内置 8 款知趣青年插画头像库随机分配，告别千篇一律
        info.setAvatarUrl(PresetAssets.pickRandomAvatarUrl());
        info.setCoverUrl(null);
        info.setPhoneNumber(form.getPhoneNumber());
        info.setEmail(form.getEmail());
        info.setGender("unknown");
        info.setFollowers(0L);
        info.setFollowing(0L);
        info.setPoints(0L);
        info.setLikes(0L);
        info.setViews(0L);
        return info;
    }

    private String generateNumericId() {
        return NanoIdUtils.randomNanoId(new SecureRandom(), DIGITS, 10);
    }
}
