package com.zhilin.community.service;

import com.zhilin.community.pojo.Result;
import com.zhilin.community.pojo.database.Information;
import com.zhilin.community.pojo.database.User;
import com.zhilin.community.pojo.login.LoginResponse;
import com.zhilin.community.pojo.login.UserInfo;
import com.zhilin.community.utils.JwtUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class LoginService {
    private final UserService userService;
    private final PasswordEncoder passwordEncoder;

    public Result validateLogin(String account, String rawPassword) {
        User loginUser = findUserByIdentifier(account);
        if (loginUser == null || !validateCredentials(rawPassword, loginUser.getPasswordHash())) {
            log.warn("普通用户登录失败 - 账号: {}", account);
            return Result.error("账号或密码错误");
        }
        if ("frozen".equals(loginUser.getStatus()) || "banned".equals(loginUser.getStatus())) {
            log.warn("异常状态账号尝试登录 - 账号: {}, status={}", loginUser.getChatNumber(), loginUser.getStatus());
            return Result.error("该账号已被冻结或封禁，请联系管理员");
        }
        return buildSuccessResponse(loginUser, "用户");
    }

    public Result validateAdminLogin(String account, String rawPassword) {
        User loginUser = userService.checkAdminByChatNumber(account);
        if (loginUser == null || !validateCredentials(rawPassword, loginUser.getPasswordHash())) {
            log.warn("管理员登录失败 - 账号: {}", account);
            return Result.error("账号或密码错误");
        }
        if ("frozen".equals(loginUser.getStatus()) || "banned".equals(loginUser.getStatus())) {
            return Result.error("管理员账号已被禁用");
        }
        return buildSuccessResponse(loginUser, "管理员");
    }

    private User findUserByIdentifier(String account) {
        try {
            if (isEmail(account)) {
                return userService.findUserByEmail(account);
            } else if (isPhone(account)) {
                return userService.findUserByPhoneNumber(account);
            } else {
                return userService.findUserByChatNumber(account);
            }
        } catch (Exception e) {
            log.debug("用户查找失败 - 账号: {}", account);
            return null;
        }
    }

    private boolean validateCredentials(String rawPassword, String encodedPassword) {
        if (encodedPassword == null || encodedPassword.isBlank()) {
            return false;
        }
        return passwordEncoder.matches(rawPassword, encodedPassword);
    }

    private Result buildSuccessResponse(User user, String label) {
        Map<String, Object> claims = buildJwtClaims(user);
        String token = JwtUtils.generateJwt(claims);

        log.info("{}登录成功 - ID: {} | 社区号: {} | 角色: {}", label, user.getUserId(), user.getChatNumber(), user.getRole());
        updateLoginInfo(user.getChatNumber());

        return Result.success(new LoginResponse(token, buildUserInfo(user)));
    }

    private Map<String, Object> buildJwtClaims(User user) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("id", user.getUserId());
        claims.put("chat_number", user.getChatNumber());
        claims.put("role", user.getRole() != null ? user.getRole() : "user");
        if (user.getRegisterDate() != null) {
            claims.put("register_date", user.getRegisterDate().toString());
        }
        return claims;
    }

    private void updateLoginInfo(String account) {
        try {
            userService.updateLastLogin(Instant.now(), account);
        } catch (DataAccessException e) {
            log.error("更新登录时间失败 - 账号: {}", account, e);
        }
    }

    private UserInfo buildUserInfo(User user) {
        Information info = userService.getInformationByUserId(user.getUserId());
        String nickname = (info != null && info.getNickname() != null && !info.getNickname().isBlank())
                ? info.getNickname()
                : user.getChatNumber();
        return new UserInfo(
                user.getUserId(),
                user.getChatNumber(),
                nickname,
                info != null ? info.getAvatarUrl() : "/default_avatar.png",
                info != null ? info.getCoverUrl() : null,
                user.getRole() != null ? user.getRole() : "user"
        );
    }

    private boolean isEmail(String input) {
        return input.matches("^\\w+([-+.]\\w+)*@\\w+([-.]\\w+)*\\.\\w+([-.]\\w+)*$");
    }

    private boolean isPhone(String input) {
        return input.matches("^1[3-9]\\d{9}$");
    }
}
