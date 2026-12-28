package com.zhilin.community.controller;

import com.zhilin.community.pojo.message.HeartbeatMessage;
import com.zhilin.community.service.PresenceService;
import com.zhilin.community.websocket.SessionManager;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Controller;

import java.security.Principal;

@Controller
@RequiredArgsConstructor
public class HeartbeatController {

    private final SessionManager sessionManager;
    private final PresenceService presenceService;

    @MessageMapping("/heartbeat")
    public void handleHeartbeat(StompHeaderAccessor headers, @Payload HeartbeatMessage message) {
        String sessionId = headers.getSessionId();
        Principal user = headers.getUser();
        String userIdStr = user != null ? user.getName() : null;
        sessionManager.updateSessionActivity(sessionId, userIdStr, message != null ? message.getDeviceName() : null);

        if (userIdStr != null) {
            try {
                presenceService.refreshPresence(Long.valueOf(userIdStr));
            } catch (NumberFormatException ignored) {
            }
        }
    }
}
