package com.zhilin.community.service;

import com.zhilin.community.websocket.SessionManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.messaging.Message;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.messaging.SessionConnectedEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

import java.time.Duration;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PresenceAndSessionTest {

    @Mock
    private RelationService relationService;
    @Mock
    private RedisTemplate<String, Object> redisTemplate;
    @Mock
    private ValueOperations<String, Object> valueOperations;
    @Mock
    private SimpMessagingTemplate messagingTemplate;

    private PresenceService presenceService;

    @BeforeEach
    void setUp() {
        presenceService = new PresenceService(relationService, redisTemplate, messagingTemplate);
    }

    @Test
    void touchPresence_RestoresOnlineAndNotifiesOnceThenThrottles() {
        when(redisTemplate.hasKey("presence:user:2")).thenReturn(false);
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(relationService.getFriendIds(2L)).thenReturn(List.of(1L));

        presenceService.touchPresence(2L);
        presenceService.touchPresence(2L);

        verify(valueOperations, times(1)).set("presence:user:2", "online", Duration.ofMinutes(5));
        verify(messagingTemplate, times(1)).convertAndSendToUser(
                eq("1"),
                eq("/queue/presence"),
                eq(Map.of("userId", 2L, "status", "online"))
        );
    }

    @Test
    void updatePresenceOffline_DeletesKeyClearsThrottleAndNotifiesContacts() {
        when(redisTemplate.hasKey("presence:user:2")).thenReturn(false);
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(relationService.getFriendIds(2L)).thenReturn(List.of(1L));

        presenceService.touchPresence(2L);
        presenceService.updatePresence(2L, false);

        verify(redisTemplate).delete("presence:user:2");
        verify(messagingTemplate).convertAndSendToUser(
                eq("1"),
                eq("/queue/presence"),
                eq(Map.of("userId", 2L, "status", "offline"))
        );

        // 下线清除节流缓存后，再次请求可立刻恢复在线
        presenceService.touchPresence(2L);
        verify(valueOperations, times(2)).set("presence:user:2", "online", Duration.ofMinutes(5));
    }

    @Test
    void sessionDisconnect_RemovesWsSessionWithoutForcingUserOffline() {
        PresenceService mockPresence = mock(PresenceService.class);
        SessionManager sessionManager = new SessionManager(mockPresence);

        StompHeaderAccessor connectHeaders = StompHeaderAccessor.create(StompCommand.CONNECTED);
        connectHeaders.setSessionId("ws-sess-1");
        connectHeaders.setUser(() -> "2");
        Message<byte[]> connectMsg = MessageBuilder.createMessage(new byte[0], connectHeaders.getMessageHeaders());

        sessionManager.handleSessionConnected(new SessionConnectedEvent(this, connectMsg));
        assertThat(sessionManager.getSessions()).hasSize(1);
        verify(mockPresence).refreshPresence(2L);

        Message<byte[]> disconnectMsg = MessageBuilder.createMessage(new byte[0], connectHeaders.getMessageHeaders());
        sessionManager.handleSessionDisconnect(
                new SessionDisconnectEvent(this, disconnectMsg, "ws-sess-1", CloseStatus.NORMAL)
        );

        assertThat(sessionManager.getSessions()).isEmpty();
        verify(mockPresence, never()).updatePresence(2L, false);
    }
}
