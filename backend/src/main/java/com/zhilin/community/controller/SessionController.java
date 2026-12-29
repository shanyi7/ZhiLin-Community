package com.zhilin.community.controller;

import com.zhilin.community.pojo.Result;
import com.zhilin.community.pojo.database.ChatSession;
import com.zhilin.community.pojo.page.PageParam;
import com.zhilin.community.pojo.session.SessionCreateRequest;
import com.zhilin.community.security.AuthUser;
import com.zhilin.community.security.CurrentUser;
import com.zhilin.community.service.ChatSessionService;
import com.zhilin.community.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;

@RestController
@RequestMapping("/chat/sessions")
@RequiredArgsConstructor
public class SessionController {
    private final ChatSessionService sessionService;
    private final UserService userService;

    @GetMapping
    public Result getSessions(
            @CurrentUser AuthUser currentUser,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "20") Integer pageSize) {
        return Result.success(sessionService.getUserSessions(currentUser.userId().longValue(), new PageParam(pageNum, pageSize)));
    }

    @PutMapping("/reset-unread")
    public Result resetUnread(@CurrentUser AuthUser currentUser, @RequestParam String sessionId) {
        if (sessionId == null || !sessionId.startsWith(currentUser.userId() + "_")) {
            return Result.error("无权操作该会话");
        }
        sessionService.resetUnreadCount(sessionId);
        return Result.success();
    }

    @PostMapping("/create")
    public Result create(@CurrentUser AuthUser currentUser, @RequestBody SessionCreateRequest request) {
        if (request == null || request.getContactId() == null) {
            return Result.error("目标联系人不能为空");
        }
        Integer userId = currentUser.userId();
        Integer contactId = request.getContactId();
        if (userId.equals(contactId)) {
            return Result.error("不能与自己创建会话");
        }
        if (userService.getUserByID(contactId) == null) {
            return Result.error("目标联系人不存在");
        }

        String sessionId = userId + "_" + contactId;
        ChatSession existSession = sessionService.selectChatSession(sessionId);
        if (existSession != null) {
            return Result.success(sessionId);
        }
        try {
            buildSession(userId, contactId, sessionId);
        } catch (DuplicateKeyException ignored) {
            // 并发创建幂等容错
        }

        String receiverSessionId = contactId + "_" + userId;
        if (sessionService.selectChatSession(receiverSessionId) == null) {
            try {
                buildSession(contactId, userId, receiverSessionId);
            } catch (DuplicateKeyException ignored) {
            }
        }
        return Result.success(sessionId);
    }

    @GetMapping("/check")
    public Result check(@CurrentUser AuthUser currentUser, @RequestParam String contactId) {
        String sessionId = currentUser.userId() + "_" + contactId;
        ChatSession existSession = sessionService.selectChatSession(sessionId);
        return existSession == null ? Result.success() : Result.success(existSession);
    }

    private void buildSession(Integer ownerId, Integer contactId, String sessionId) {
        ChatSession session = new ChatSession();
        session.setId(sessionId);
        session.setUserId(ownerId);
        session.setContactId(contactId);
        session.setLastMessage("");
        session.setUnreadCount(0);
        session.setLastActiveTime(Instant.now());
        sessionService.insertChatSession(session);
    }
}
