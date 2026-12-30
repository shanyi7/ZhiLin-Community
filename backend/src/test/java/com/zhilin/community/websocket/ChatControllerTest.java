package com.zhilin.community.websocket;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.zhilin.community.controller.ChatController;
import com.zhilin.community.pojo.database.ChatMessage;
import com.zhilin.community.pojo.message.MessageRequest;
import com.zhilin.community.service.ChatMessageService;
import com.zhilin.community.service.ChatPermissionService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import java.security.Principal;
import java.time.Instant;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ChatControllerTest {

    @Mock
    private ChatMessageService chatService;

    @Mock
    private ChatPermissionService chatPermissionService;

    @Mock
    private SimpMessagingTemplate messagingTemplate;

    @Spy
    private ObjectMapper objectMapper = new ObjectMapper();

    @InjectMocks
    private ChatController chatController;

    @Test
    void handleMessage_UsesAuthenticatedPrincipalOverForgedSenderId() {
        MessageRequest request = new MessageRequest();
        request.setSenderId(999); // 客户端伪造的发送者ID
        request.setReceiverId(456);
        request.setTempId("temp-789");
        request.setContent("Hello");
        request.setMessageType(MessageRequest.MessageType.TEXT);
        request.setTimestamp(Instant.now().toString());

        Principal principal = () -> "123"; // JWT 验签后的真实用户ID
        when(chatService.saveMessage(any(ChatMessage.class))).thenReturn(1L);

        chatController.handleMessage(request, principal);

        ArgumentCaptor<ChatMessage> msgCaptor = ArgumentCaptor.forClass(ChatMessage.class);
        verify(chatService).saveMessage(msgCaptor.capture());
        assertThat(msgCaptor.getValue().getSenderId()).isEqualTo(123);
        assertThat(msgCaptor.getValue().getReceiverId()).isEqualTo(456);
        assertThat(msgCaptor.getValue().getTimestamp()).isNotNull();

        verify(messagingTemplate).convertAndSendToUser(
                eq("123"),
                eq("/queue/ack"),
                any(Map.class)
        );
        verify(messagingTemplate).convertAndSendToUser(
                eq("456"),
                eq("/queue/messages"),
                any(ChatMessage.class)
        );
    }

    @Test
    @SuppressWarnings("unchecked")
    void handleMessage_BlocksWhenPermissionDeniedAndNotifiesSenderOnly() {
        MessageRequest request = new MessageRequest();
        request.setReceiverId(456);
        request.setTempId("temp-blocked");
        request.setContent("第二条打招呼消息");
        request.setMessageType(MessageRequest.MessageType.TEXT);

        Principal principal = () -> "123";
        when(chatPermissionService.checkSendAllowed(123, 456, MessageRequest.MessageType.TEXT))
                .thenReturn("对方尚未回复或关注你，回复前仅可发送 1 条打招呼消息");

        chatController.handleMessage(request, principal);

        verify(chatService, never()).saveMessage(any());
        verify(messagingTemplate, never()).convertAndSendToUser(eq("456"), eq("/queue/messages"), any());

        ArgumentCaptor<Map<String, Object>> ackCaptor = ArgumentCaptor.forClass(Map.class);
        verify(messagingTemplate).convertAndSendToUser(eq("123"), eq("/queue/ack"), ackCaptor.capture());
        assertThat(ackCaptor.getValue().get("status")).isEqualTo("blocked");
        assertThat(ackCaptor.getValue().get("tempId")).isEqualTo("temp-blocked");
        assertThat(String.valueOf(ackCaptor.getValue().get("reason"))).contains("1 条");
    }
}
