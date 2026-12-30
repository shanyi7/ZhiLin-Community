package com.zhilin.community.task;

import com.zhilin.community.websocket.SessionManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class HeartbeatTask {

    private static final long TIMEOUT_MILLIS = 180_000L;

    private final SessionManager sessionManager;

    @Scheduled(fixedRate = 30_000)
    public void checkHeartbeatTimeout() {
        int removed = sessionManager.removeExpiredSessions(TIMEOUT_MILLIS);
        if (removed > 0) {
            log.debug("已清理过期WebSocket会话数量: {}", removed);
        }
    }
}
