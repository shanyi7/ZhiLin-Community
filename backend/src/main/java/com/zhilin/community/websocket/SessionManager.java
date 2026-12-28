package com.zhilin.community.websocket;

import com.zhilin.community.pojo.session.SessionState;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionConnectedEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

import java.security.Principal;
import java.util.Collection;
import java.util.Collections;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
public class SessionManager {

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
            sessionMap.remove(sessionId);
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
        int before = sessionMap.size();
        sessionMap.entrySet().removeIf(entry -> (now - entry.getValue().getLastActive()) > timeoutMillis);
        return before - sessionMap.size();
    }

    public Collection<SessionState> getSessions() {
        return Collections.unmodifiableCollection(sessionMap.values());
    }
}
