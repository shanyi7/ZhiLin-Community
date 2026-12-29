package com.zhilin.community.websocket;

import com.zhilin.community.pojo.session.SessionState;
import com.zhilin.community.service.PresenceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionConnectedEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

import java.security.Principal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
@RequiredArgsConstructor
public class SessionManager {

    private final PresenceService presenceService;
    private final ConcurrentHashMap<String, SessionState> sessionMap = new ConcurrentHashMap<>(512);

    @EventListener
    public void handleSessionConnected(SessionConnectedEvent event) {
        StompHeaderAccessor accessor = StompHeaderAccessor.wrap(event.getMessage());
        String sessionId = accessor.getSessionId();
        Principal user = accessor.getUser();
        if (sessionId != null && user != null) {
            sessionMap.put(sessionId, new SessionState(
                    sessionId,
                    user.getName(),
                    "web",
                    System.currentTimeMillis()
            ));
            log.debug("WebSocket session connected: sessionId={}, userId={}", sessionId, user.getName());
        }
    }

    @EventListener
    public void handleSessionDisconnect(SessionDisconnectEvent event) {
        String sessionId = event.getSessionId();
        if (sessionId != null) {
            SessionState removed = sessionMap.remove(sessionId);
            if (removed != null && removed.getUserId() != null) {
                markOfflineIfNoOtherSessions(removed.getUserId());
            }
            log.debug("WebSocket session disconnected: sessionId={}", sessionId);
        }
    }

    public void updateSessionActivity(String sessionId, String userId, String deviceInfo) {
        if (sessionId == null) {
            return;
        }
        sessionMap.compute(sessionId, (key, existing) -> {
            long now = System.currentTimeMillis();
            if (existing == null) {
                return new SessionState(sessionId, userId, deviceInfo, now);
            }
            existing.setLastActive(now);
            if (deviceInfo != null) {
                existing.setDeviceInfo(deviceInfo);
            }
            return existing;
        });
    }

    public int removeExpiredSessions(long timeoutMillis) {
        long now = System.currentTimeMillis();
        List<String> expiredUserIds = new ArrayList<>();
        int removed = 0;
        for (var entry : sessionMap.entrySet()) {
            if ((now - entry.getValue().getLastActive()) > timeoutMillis) {
                if (sessionMap.remove(entry.getKey(), entry.getValue())) {
                    removed++;
                    if (entry.getValue().getUserId() != null) {
                        expiredUserIds.add(entry.getValue().getUserId());
                    }
                }
            }
        }
        expiredUserIds.stream().distinct().forEach(this::markOfflineIfNoOtherSessions);
        return removed;
    }

    private void markOfflineIfNoOtherSessions(String userIdStr) {
        boolean stillConnected = sessionMap.values().stream()
                .anyMatch(s -> userIdStr.equals(s.getUserId()));
        if (!stillConnected) {
            try {
                presenceService.updatePresence(Long.parseLong(userIdStr), false);
            } catch (Exception e) {
                log.debug("清理用户 {} 离线状态失败: {}", userIdStr, e.getMessage());
            }
        }
    }

    public Collection<SessionState> getSessions() {
        return Collections.unmodifiableCollection(sessionMap.values());
    }
}
