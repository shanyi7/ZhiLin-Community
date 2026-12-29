package com.zhilin.community.controller;

import com.zhilin.community.pojo.Result;
import com.zhilin.community.pojo.message.MarkReadRequest;
import com.zhilin.community.security.AuthUser;
import com.zhilin.community.security.CurrentUser;
import com.zhilin.community.service.ChatMessageService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeParseException;

@RestController
@RequestMapping("/chat/messages")
@RequiredArgsConstructor
public class MessageController {
    private final ChatMessageService messageService;

    @GetMapping("/history")
    public Result getHistory(
            @CurrentUser AuthUser currentUser,
            @RequestParam Long contactId,
            @RequestParam(required = false) String beforeTime,
            @RequestParam(defaultValue = "10") int size) {
        int safeSize = Math.min(Math.max(size, 1), 100);
        Instant beforeInstant = parseBeforeTime(beforeTime);
        return Result.success(messageService.getMessageHistory(currentUser.userId().longValue(), contactId, beforeInstant, safeSize));
    }

    private Instant parseBeforeTime(String raw) {
        if (raw == null || raw.isBlank()) {
            return Instant.now();
        }
        try {
            return Instant.parse(raw.trim());
        } catch (DateTimeParseException ignored) {
            try {
                return LocalDateTime.parse(raw.trim()).atZone(ZoneId.of("Asia/Shanghai")).toInstant();
            } catch (DateTimeParseException e) {
                return Instant.now();
            }
        }
    }

    @PostMapping("/markRead")
    public Result markAsRead(@CurrentUser AuthUser currentUser, @RequestBody MarkReadRequest request) {
        if (request == null || request.getContactId() == null) {
            return Result.error("联系人ID不能为空");
        }
        messageService.batchMarkRead(currentUser.userId().longValue(), request.getContactId());
        return Result.success();
    }
}
