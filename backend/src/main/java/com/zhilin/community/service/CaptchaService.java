package com.zhilin.community.service;

import com.zhilin.community.exception.BusinessException;
import com.zhilin.community.utils.CodeGeneratorUtil;
import com.zhilin.community.utils.RedisUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import java.security.MessageDigest;
import java.util.concurrent.TimeUnit;

@Service
public class CaptchaService {

    private static final int MAX_ATTEMPTS = 3; // 最大尝试次数
    private static final String CAPTCHA_PREFIX = "captcha:";
    private static final String ATTEMPT_PREFIX = "attempt:";

    @Autowired
    private RedisUtils redisUtils;

    // 生成验证码（可调用工具类）
    public String generateCode() {
        return CodeGeneratorUtil.generateRandomCode(6);
    }

    // 存储验证码（业务逻辑+存储封装）
    public void storeCode(String email, String code) {
        String hashedCode = DigestUtils.md5DigestAsHex(code.getBytes());
        redisUtils.set(CAPTCHA_PREFIX + email, hashedCode, 300, TimeUnit.SECONDS);  // 5分钟过期
        // 存整型 0（而非带引号的 JSON 字符串 "0"），避免 Redis INCRBY 报错
        redisUtils.set(ATTEMPT_PREFIX + email, 0, 300, TimeUnit.SECONDS);
    }

    // 验证码核验（核心业务逻辑）
    public boolean verifyCode(String email, String inputCode) {
        // 1. 检查尝试次数（安全判空并兼容数字/字符串）
        String attemptKey = ATTEMPT_PREFIX + email;
        Object attemptObj = redisUtils.get(attemptKey);
        int attempts = 0;
        if (attemptObj instanceof Number num) {
            attempts = num.intValue();
        } else if (attemptObj != null) {
            try {
                attempts = Integer.parseInt(attemptObj.toString().replace("\"", "").trim());
            } catch (NumberFormatException ignored) {
                attempts = 0;
            }
        }
        if (attempts >= MAX_ATTEMPTS) {
            throw new BusinessException("ATTEMPT MAX", "验证码尝试次数已达上限，请重新获取验证码");
        }

        // 2. 获取存储的哈希值
        String captchaKey = CAPTCHA_PREFIX + email;
        Object storedObj = redisUtils.get(captchaKey);
        String storedHash = storedObj != null ? storedObj.toString() : null;
        if (storedHash == null) {
            throw new BusinessException("EXPIRED", "验证码已过期");
        }

        // 3. 生成输入验证码的哈希
        String inputHash = DigestUtils.md5DigestAsHex(inputCode.getBytes());

        // 4. 安全比对（防止时序攻击）
        boolean isValid = MessageDigest.isEqual(storedHash.getBytes(), inputHash.getBytes());

        if (isValid) {
            // 5. 验证成功清除数据
            redisUtils.delete(captchaKey);
            redisUtils.delete(attemptKey);
            return true;
        } else {
            // 6. 失败时直接回写递增后的整数值，兼容 Jackson 序列化器且永不抛 Redis INCR 类型异常
            redisUtils.set(attemptKey, attempts + 1, 300, TimeUnit.SECONDS);
            return false;
        }
    }
}