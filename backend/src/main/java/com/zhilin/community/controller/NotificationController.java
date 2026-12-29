package com.zhilin.community.controller;

import com.github.pagehelper.PageInfo;
import com.zhilin.community.pojo.Result;
import com.zhilin.community.pojo.database.Declaration;
import com.zhilin.community.pojo.notify.DeclareNotify;
import com.zhilin.community.pojo.notify.InteractionNotify;
import com.zhilin.community.pojo.notify.LikeNotify;
import com.zhilin.community.pojo.request.MarkNotifyReadRequest;
import com.zhilin.community.security.AuthUser;
import com.zhilin.community.security.CurrentUser;
import com.zhilin.community.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/notify")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping("/interactions")
    public Result getInteractionNotify(@CurrentUser AuthUser currentUser,
                                       @RequestParam(defaultValue = "all") String type,
                                       @RequestParam(defaultValue = "1") Integer pageNum,
                                       @RequestParam(defaultValue = "5") Integer pageSize) {
        String resolvedType = "all".equals(type) ? null : type;
        PageInfo<InteractionNotify> notifyList = notificationService.getInteractionNotify(
                currentUser.userId(), resolvedType, pageNum, pageSize);
        return Result.success(notifyList);
    }

    @GetMapping("/likes")
    public Result getLikeNotify(@CurrentUser AuthUser currentUser,
                                @RequestParam(defaultValue = "all") String type,
                                @RequestParam(defaultValue = "1") Integer pageNum,
                                @RequestParam(defaultValue = "5") Integer pageSize) {
        String resolvedType = "all".equals(type) ? null : type;
        PageInfo<LikeNotify> notifyList = notificationService.getLikeNotify(
                currentUser.userId(), resolvedType, pageNum, pageSize);
        return Result.success(notifyList);
    }

    @GetMapping("/system")
    public Result getSystemNotify(@CurrentUser AuthUser currentUser) {
        List<DeclareNotify> notifyList = notificationService.getDeclareNotify(currentUser.userId(), null);
        return Result.success(notifyList);
    }

    @GetMapping("/declare")
    public Result getDeclarations(@RequestParam(required = false) String title,
                                  @RequestParam(defaultValue = "1") Integer pageNum,
                                  @RequestParam(defaultValue = "10") Integer pageSize) {
        PageInfo<Declaration> declarationPageInfo = notificationService.getAllDeclarations(title, pageNum, pageSize);
        return Result.success(declarationPageInfo);
    }

    @GetMapping("/unread-counts")
    public Result getUnreadCounts(@CurrentUser AuthUser currentUser) {
        return Result.success(notificationService.getUnreadCounts(currentUser.userId()));
    }

    @PutMapping("/mark-as-read")
    public Result markNotificationsAsRead(@CurrentUser AuthUser currentUser,
                                          @RequestBody MarkNotifyReadRequest request) {
        if (request == null || request.getNotifyType() == null) {
            return Result.error("通知类型不能为空");
        }
        notificationService.markNotificationsAsRead(currentUser.userId(), request.getNotifyType());
        return Result.success(request.getNotifyType() + "未读通知标为已读成功！");
    }
}
