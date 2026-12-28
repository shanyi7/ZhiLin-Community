package com.zhilin.community.controller;

import com.zhilin.community.pojo.Result;
import com.zhilin.community.security.AuthUser;
import com.zhilin.community.security.CurrentUser;
import com.zhilin.community.service.PresenceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/presence")
@RequiredArgsConstructor
public class PresenceController {

    private final PresenceService presenceService;

    @PutMapping("/{userId}")
    public Result updatePresence(@CurrentUser AuthUser currentUser,
                                 @PathVariable Long userId,
                                 @RequestParam boolean online) {
        // 防水平越权：仅更新当前登录用户自身在线状态
        presenceService.updatePresence(currentUser.userId().longValue(), online);
        return online ? Result.success("用户上线成功") : Result.success("用户离线成功");
    }

    @GetMapping("/bulk")
    public Result getBulkPresence(@RequestParam List<Long> userIds) {
        Map<Long, Boolean> presenceMap = presenceService.getBulkPresence(userIds);
        return Result.success(presenceMap);
    }
}
