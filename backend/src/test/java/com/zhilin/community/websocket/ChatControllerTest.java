package com.zhilin.community.websocket;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.zhilin.community.controller.ChatController;
import com.zhilin.community.pojo.database.ChatMessage;
import com.zhilin.community.pojo.message.MessageRequest;
import com.zhilin.community.service.ChatMessageService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import java.time.Instant;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ChatControllerTest {

    @Mock
    private ChatMessageService chatService;

    @Mock
    private SimpMessagingTemplate messagingTemplate;

    @Spy
    private ObjectMapper objectMapper = new ObjectMapper();

    @InjectMocks
    private ChatController chatController;

    @Test
    void handleMessage_SendsAckAndMessage() {
        MessageRequest request = new MessageRequest();
        request.setSenderId(123);
        request.setReceiverId(456);
        request.setTempId("temp-789");
        request.setContent("Hello");
        request.setMessageType(MessageRequest.MessageType.TEXT);
        request.setTimestamp(Instant.now().toString());

        when(chatService.saveMessage(any(ChatMessage.class))).thenReturn(1L);

        chatController.handleMessage(request);

        verify(chatService).saveMessage(any(ChatMessage.class));
        verify(messagingTemplate).convertAndSendToUser(
                eq("123"),
                eq("/queue/ack"),
                any(String.class)
        );
        verify(messagingTemplate).convertAndSendToUser(
                eq("456"),
                eq("/queue/messages"),
                any(ChatMessage.class)
        );
    }
}
