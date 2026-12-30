package com.zhilin.community.controller;

import com.github.pagehelper.PageInfo;
import com.zhilin.community.pojo.Result;
import com.zhilin.community.pojo.database.Information;
import com.zhilin.community.pojo.database.User;
import com.zhilin.community.pojo.follows.FollowingData;
import com.zhilin.community.pojo.session.NewSession;
import com.zhilin.community.pojo.user.BindRequest;
import com.zhilin.community.pojo.user.Details;
import com.zhilin.community.pojo.user.UpdateForm;
import com.zhilin.community.security.AuthUser;
import com.zhilin.community.security.CurrentUser;
import com.zhilin.community.service.*;
import com.zhilin.community.utils.PresetAssets;
import com.zhilin.community.utils.RedisUtils;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {
    private static final ZoneId APP_ZONE = ZoneId.of("Asia/Shanghai");
    private static final Set<String> ALLOWED_DM_POLICIES = Set.of("all", "following", "mutual", "none");

    private final AccountService accountService;
    private final UserService userService;
    private final InformationService informationService;
    private final RelationService relationService;
    private final FollowService followService;
    private final CaptchaService captchaService;
    private final RedisUtils redisUtils;

    @GetMapping("/presets")
    public Result getPresets() {
        return Result.success(Map.of(
                "avatars", PresetAssets.PRESET_AVATARS,
                "covers", PresetAssets.PRESET_COVERS,
                "defaultCoverUrl", PresetAssets.DEFAULT_COVER_URL
        ));
    }

    @GetMapping("/profile/{chatNumber}")
    public Result getUserProfile(@CurrentUser AuthUser currentUser, @PathVariable String chatNumber) {
        Information profileInfo = userService.getInformationByChatNumber(chatNumber);
        if (profileInfo != null) {
            var profile = profileInfo.getProfile();
            if (profile.getUserId() == null) {
                User user = userService.getUserByChatNumber(chatNumber);
                if (user != null) {
                    profile.setUserId(user.getUserId());
                }
            }
            if (currentUser != null && profile.getUserId() != null && !currentUser.userId().equals(profile.getUserId())) {
                boolean isFollowing = followService.isFollowing(currentUser.userId(), profile.getUserId());
                boolean isFollowedBy = followService.isFollowing(profile.getUserId(), currentUser.userId());
                profile.setIsFollowing(isFollowing);
                profile.setIsFollowedBy(isFollowedBy);
                profile.setIsMutual(isFollowing && isFollowedBy);
            } else {
                profile.setIsFollowing(false);
                profile.setIsFollowedBy(false);
                profile.setIsMutual(false);
            }
            return Result.success(profile);
        }
        return Result.error("获取用户信息失败");
    }

    @GetMapping("/search")
    public Result searchUsers(@CurrentUser AuthUser currentUser,
                              @RequestParam String keyword,
                              @RequestParam(defaultValue = "12") Integer limit) {
        String normalized = keyword == null ? "" : keyword.trim();
        if (normalized.startsWith("@")) {
            normalized = normalized.substring(1).trim();
        }
        if (normalized.isEmpty()) {
            return Result.success(Collections.emptyList());
        }
        int safeLimit = Math.max(1, Math.min(limit != null ? limit : 12, 30));
        int viewerId = currentUser != null ? currentUser.userId() : -1;
        return Result.success(userService.searchUsers(normalized, viewerId, safeLimit));
    }

    @GetMapping("/privacy")
    public Result getPrivacySettings(@CurrentUser AuthUser currentUser) {
        String dmPolicy = userService.getDmPolicyByUserId(currentUser.userId());
        return Result.success(Map.of("dmPolicy", dmPolicy));
    }

    @PutMapping("/privacy")
    public Result updatePrivacySettings(@CurrentUser AuthUser currentUser,
                                        @RequestBody Map<String, String> payload) {
        String dmPolicy = payload != null ? payload.get("dmPolicy") : null;
        if (!StringUtils.hasText(dmPolicy) || !ALLOWED_DM_POLICIES.contains(dmPolicy.trim())) {
            return Result.error("不支持的私信隐私策略");
        }
        String normalized = dmPolicy.trim();
        boolean updated = userService.updateDmPolicy(currentUser.userId(), normalized);
        return updated ? Result.success(Map.of("dmPolicy", normalized)) : Result.error("隐私设置更新失败");
    }

    @GetMapping("/stats/{chatNumber}")
    public Result getUserStats(@PathVariable String chatNumber) {
        Information profileInfo = userService.getInformationByChatNumber(chatNumber);
        if (profileInfo != null) {
            return Result.success(profileInfo.getStats());
        }
        return Result.error("获取用户信息失败");
    }

    @GetMapping("/info/{chatNumber}")
    public Result getUserInfo(@CurrentUser AuthUser currentUser, @PathVariable String chatNumber) {
        Information profileInfo = userService.getInformationByChatNumber(chatNumber);
        if (profileInfo != null) {
            Details details = profileInfo.getDetails();
            boolean isSelfOrAdmin = currentUser.isAdmin() || chatNumber.equals(currentUser.chatNumber());
            if (!isSelfOrAdmin && details != null) {
                // 非本人查看他人主页时隐藏敏感个人隐私字段
                details.setPhoneNumber(null);
                details.setEmail(null);
                details.setBirthday(null);
                details.setAddress(null);
            }
            return Result.success(details);
        }
        return Result.error("获取用户信息失败");
    }

    @PutMapping("/update")
    public Result updateUserInfo(@CurrentUser AuthUser currentUser, @Valid @RequestBody UpdateForm updateForm) {
        // 防水平越权：仅允许修改当前登录用户自身资料；空字符串 gender 转为 null 防止 ENUM 报错
        updateForm.setChatNumber(currentUser.chatNumber());
        if (updateForm.getGender() != null && updateForm.getGender().isBlank()) {
            updateForm.setGender(null);
        }
        boolean res = userService.updateInfo(updateForm);
        return res ? Result.success("更新用户资料成功") : Result.error("更新用户资料失败");
    }

    @GetMapping("/check")
    public Result check(@RequestParam String account) {
        User user = userService.getUserByChatNumber(account);
        if (user != null) {
            Information profileInfo = userService.getInformationByChatNumber(user.getChatNumber());
            if (profileInfo == null) {
                return Result.error("用户资料不存在");
            }
            NewSession session = profileInfo.getNewSession();
            session.setUserId(user.getUserId());
            session.setChatNumber(account);
            return Result.success(session);
        }
        return Result.error("当前用户不存在");
    }

    @GetMapping("/session")
    public Result getSessionInfo(@RequestParam int targetUserId) {
        return buildSessionInfoResult(targetUserId);
    }

    @GetMapping("/session/{targetUserId}")
    public Result getSessionInfoByPath(@PathVariable int targetUserId) {
        return buildSessionInfoResult(targetUserId);
    }

    private Result buildSessionInfoResult(int targetUserId) {
        User targetUser = userService.getUserByID(targetUserId);
        Information profileInfo = userService.getInformationByUserId(targetUserId);
        if (targetUser == null || profileInfo == null) {
            return Result.error("目标用户不存在");
        }
        NewSession session = profileInfo.getNewSession();
        session.setUserId(targetUserId);
        session.setChatNumber(targetUser.getChatNumber());
        return Result.success(session);
    }

    @PostMapping("/bind")
    public Result changeBind(@CurrentUser AuthUser currentUser, @Valid @RequestBody BindRequest request) {
        String email = request.getAccount().trim();
        // 1. 校验邮箱唯一性，防止抢占他人邮箱或造成多账号同邮箱登录异常
        String existingOwner = userService.getChatNumberByEmail(email);
        if (StringUtils.hasText(existingOwner) && !existingOwner.equals(currentUser.chatNumber())) {
            return Result.error("该邮箱已被其他社区账号绑定");
        }
        // 2. 强制要求经过邮箱验证码核验（支持 /verify-code 签发的 bindToken 或直接传入 6 位验证码）
        String verifiedKey = AuthController.BIND_VERIFIED_PREFIX + email;
        Object storedToken = redisUtils.get(verifiedKey);
        boolean verified = false;
        if (storedToken != null) {
            String tokenStr = storedToken.toString();
            if (!StringUtils.hasText(request.getBindToken()) || tokenStr.equals(request.getBindToken().trim())) {
                verified = true;
                redisUtils.delete(verifiedKey);
            }
        }
        if (!verified && StringUtils.hasText(request.getCode())) {
            verified = captchaService.verifyCode(email, request.getCode().trim());
        }
        if (!verified) {
            return Result.error("请先完成邮箱验证码核验");
        }
        boolean res = userService.updateEmail(email, currentUser.chatNumber());
        return res ? Result.success("邮箱绑定成功") : Result.error("邮箱绑定失败");
    }

    @GetMapping("/following")
    public Result getFollowing(@CurrentUser AuthUser currentUser, @RequestParam int userId) {
        List<FollowingData> followingDataList = followService.getFollowingData(userId, currentUser.userId());
        return Result.success(followingDataList);
    }

    @GetMapping("/followers")
    public Result getFans(@CurrentUser AuthUser currentUser, @RequestParam int userId) {
        List<FollowingData> fansDataList = followService.getFansData(userId, currentUser.userId());
        return Result.success(fansDataList);
    }

    @PostMapping("/follow/{followedId}")
    public Result setFollowing(@CurrentUser AuthUser currentUser, @PathVariable int followedId) {
        int followerId = currentUser.userId();
        if (followerId == followedId) {
            return Result.error("不能关注自己");
        }
        relationService.setFollowing(followerId, followedId);
        return Result.success("关注成功");
    }

    @DeleteMapping("/follow/{followedId}")
    public Result deleteFollowing(@CurrentUser AuthUser currentUser, @PathVariable int followedId) {
        relationService.cancelFollowing(currentUser.userId(), followedId);
        return Result.success();
    }

    @GetMapping("/accounts")
    public Result getAccounts(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String chatNumber,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate
    ) {
        Instant startInstant = startDate != null ? startDate.atStartOfDay(APP_ZONE).toInstant() : null;
        Instant endInstant = endDate != null ? endDate.plusDays(1).atStartOfDay(APP_ZONE).toInstant() : null;
        PageInfo<User> pageInfo = accountService.getUsersAccount(pageNum, pageSize, chatNumber, status, startInstant, endInstant);
        return Result.success(pageInfo);
    }

    @GetMapping("/info")
    public Result getUsersInfo(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String nickname,
            @RequestParam(required = false) String gender,
            @RequestParam(required = false) String community
    ) {
        PageInfo<Information> pageInfo = informationService.getUsersInfo(pageNum, pageSize, nickname, gender, community);
        return Result.success(pageInfo);
    }
}
