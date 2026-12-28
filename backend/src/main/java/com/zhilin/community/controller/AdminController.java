package com.zhilin.community.controller;

import com.github.pagehelper.PageInfo;
import com.zhilin.community.pojo.Result;
import com.zhilin.community.pojo.admin.*;
import com.zhilin.community.pojo.database.Declaration;
import com.zhilin.community.security.AuthUser;
import com.zhilin.community.security.CurrentUser;
import com.zhilin.community.service.AdminService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Map;

@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    @GetMapping("/dashboard/stats")
    public Result getDashboardStats() {
        return Result.success(adminService.getDashboardStats());
    }

    @GetMapping("/accounts")
    public Result getAccounts(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String chatNumber,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String role,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate
    ) {
        Instant startInstant = startDate != null ? startDate.atStartOfDay(ZoneOffset.UTC).toInstant() : null;
        Instant endInstant = endDate != null
                ? endDate.atTime(23, 59, 59, 999_999_999).atZone(ZoneOffset.UTC).toInstant()
                : null;
        PageInfo<UserAccountVO> pageInfo = adminService.getAccounts(pageNum, pageSize, chatNumber, status, role, startInstant, endInstant);
        return Result.success(pageInfo);
    }

    @PatchMapping("/accounts/{userId}/status")
    public Result updateAccountStatus(@CurrentUser AuthUser admin,
                                      @PathVariable Integer userId,
                                      @Valid @RequestBody AccountStatusRequest request) {
        adminService.updateAccountStatus(admin.userId(), userId, request.getStatus());
        return Result.success("账号状态已更新");
    }

    @DeleteMapping("/accounts/{userId}")
    public Result deleteAccount(@CurrentUser AuthUser admin, @PathVariable Integer userId) {
        adminService.deleteUserAccount(admin.userId(), userId);
        return Result.success("账号已删除");
    }

    @GetMapping("/users/info")
    public Result getAdminUserInfoList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String nickname,
            @RequestParam(required = false) String gender,
            @RequestParam(required = false) String community
    ) {
        PageInfo<AdminUserInfoVO> pageInfo = adminService.getAdminUserInfoList(pageNum, pageSize, nickname, gender, community);
        return Result.success(pageInfo);
    }

    @PutMapping("/users/{userId}/info")
    public Result updateUserInfo(@PathVariable Integer userId,
                                 @Valid @RequestBody AdminUserInfoUpdateRequest request) {
        adminService.updateUserInfo(userId, request);
        return Result.success("用户资料修改成功");
    }

    @GetMapping("/declarations")
    public Result getDeclarations(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String noticeType
    ) {
        PageInfo<Declaration> pageInfo = adminService.getDeclarations(pageNum, pageSize, title, noticeType);
        return Result.success(pageInfo);
    }

    @PostMapping("/declarations")
    public Result createDeclaration(@CurrentUser AuthUser admin,
                                    @Valid @RequestBody DeclarationRequest request) {
        Integer id = adminService.createDeclaration(admin.userId(), request);
        return Result.success(Map.of("declareId", id));
    }

    @PutMapping("/declarations/{declareId}")
    public Result updateDeclaration(@PathVariable Integer declareId,
                                    @Valid @RequestBody DeclarationRequest request) {
        adminService.updateDeclaration(declareId, request);
        return Result.success("公告修改成功");
    }

    @DeleteMapping("/declarations/{declareId}")
    public Result deleteDeclaration(@PathVariable Integer declareId) {
        adminService.deleteDeclaration(declareId);
        return Result.success("公告已删除");
    }

    @DeleteMapping("/posts/{postId}")
    public Result deletePost(@PathVariable Integer postId) {
        adminService.deletePost(postId);
        return Result.success("帖子已删除");
    }

    @PostMapping("/posts/batch-delete")
    public Result batchDeletePosts(@Valid @RequestBody BatchIdsRequest request) {
        int count = adminService.batchDeletePosts(request.getIds());
        return Result.success(Map.of("deletedCount", count));
    }

    @DeleteMapping("/remarks/{kind}/{originId}")
    public Result deleteRemark(@PathVariable String kind, @PathVariable Integer originId) {
        adminService.deleteRemark(kind, originId);
        return Result.success("发言已删除");
    }

    @PostMapping("/remarks/batch-delete")
    public Result batchDeleteRemarks(@Valid @RequestBody BatchRemarksDeleteRequest request) {
        int count = adminService.batchDeleteRemarks(request.getItems());
        return Result.success(Map.of("deletedCount", count));
    }

    @GetMapping("/messages")
    public Result getMessages(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String senderNickname,
            @RequestParam(required = false) String messageType,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate
    ) {
        Instant startInstant = startDate != null ? startDate.atStartOfDay(ZoneOffset.UTC).toInstant() : null;
        Instant endInstant = endDate != null
                ? endDate.atTime(23, 59, 59, 999_999_999).atZone(ZoneOffset.UTC).toInstant()
                : null;
        PageInfo<AdminMessageVO> pageInfo = adminService.getAdminMessages(
                pageNum, pageSize, keyword, senderNickname, messageType, startInstant, endInstant);
        return Result.success(pageInfo);
    }
}
