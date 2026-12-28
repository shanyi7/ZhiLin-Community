package com.zhilin.community.controller;

import com.github.pagehelper.PageInfo;
import com.zhilin.community.pojo.Result;
import com.zhilin.community.pojo.database.Information;
import com.zhilin.community.pojo.database.User;
import com.zhilin.community.pojo.follows.FollowingData;
import com.zhilin.community.pojo.session.NewSession;
import com.zhilin.community.pojo.user.BindRequest;
import com.zhilin.community.pojo.user.UpdateForm;
import com.zhilin.community.security.AuthUser;
import com.zhilin.community.security.CurrentUser;
import com.zhilin.community.service.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;

@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {
    private final AccountService accountService;
    private final UserService userService;
    private final InformationService informationService;
    private final RelationService relationService;
    private final FollowService followService;

    @GetMapping("/profile/{chatNumber}")
    public Result getUserProfile(@PathVariable String chatNumber) {
        Information profileInfo = userService.getInformationByChatNumber(chatNumber);
        if (profileInfo != null) {
            return Result.success(profileInfo.getProfile());
        }
        return Result.error("获取用户信息失败");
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
    public Result getUserInfo(@PathVariable String chatNumber) {
        Information profileInfo = userService.getInformationByChatNumber(chatNumber);
        if (profileInfo != null) {
            return Result.success(profileInfo.getDetails());
        }
        return Result.error("获取用户信息失败");
    }

    @PutMapping("/update")
    public Result updateUserInfo(@CurrentUser AuthUser currentUser, @Valid @RequestBody UpdateForm updateForm) {
        // 防水平越权：仅允许修改当前登录用户自身资料
        updateForm.setChatNumber(currentUser.chatNumber());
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
        // 防水平越权：仅允许为当前登录用户绑定邮箱
        boolean res = userService.updateEmail(request.getAccount(), currentUser.chatNumber());
        return res ? Result.success("账号绑定成功") : Result.error("账号绑定失败");
    }

    @GetMapping("/following")
    public Result getFollowing(@RequestParam int userId) {
        List<FollowingData> followingDataList = followService.getFollowingData(userId);
        return Result.success(followingDataList);
    }

    @GetMapping("/followers")
    public Result getFans(@RequestParam int userId) {
        List<FollowingData> fansDataList = followService.getFansData(userId);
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
        Instant startInstant = startDate != null ? startDate.atStartOfDay(ZoneOffset.UTC).toInstant() : null;
        Instant endInstant = endDate != null
                ? endDate.atTime(23, 59, 59, 999_999_999).atZone(ZoneOffset.UTC).toInstant()
                : null;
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
