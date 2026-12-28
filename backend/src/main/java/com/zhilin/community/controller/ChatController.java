package com.zhilin.community.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zhilin.community.pojo.database.ChatMessage;
import com.zhilin.community.pojo.message.MessageRequest;
import com.zhilin.community.service.ChatMessageService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Controller
public class ChatController {

    @Autowired
    private ChatMessageService chatService;
    @Autowired
    private SimpMessagingTemplate messagingTemplate;
    @Autowired
    private ObjectMapper objectMapper;

    private static ChatMessage buildChatMessage(MessageRequest messageRequest) {
        Instant timestamp = Instant.parse(messageRequest.getTimestamp());
        ChatMessage chatMessage = new ChatMessage();
        chatMessage.setMessageType(messageRequest.getMessageType());
        chatMessage.setContent(messageRequest.getContent());
        chatMessage.setSenderId(messageRequest.getSenderId());
        chatMessage.setReceiverId(messageRequest.getReceiverId());
        chatMessage.setTimestamp(timestamp);
        chatMessage.setStatus(messageRequest.getStatus());
        return chatMessage;
    }

    @MessageMapping("/sendMessage")
    public void handleMessage(@Payload MessageRequest messageRequest) {
        ChatMessage chatMessage = buildChatMessage(messageRequest);

        try {
            chatMessage.setStatus("DELIVERED");
            Long curID = chatService.saveMessage(chatMessage);
            chatMessage.setId(curID);

            Map<String, Object> ackData = new HashMap<>();
            ackData.put("tempId", messageRequest.getTempId());
            ackData.put("status", "delivered");
            ackData.put("sessionId", chatMessage.getSessionId());

            String senderId = messageRequest.getSenderId().toString();
            String receiverId = messageRequest.getReceiverId().toString();
            String content = objectMapper.writeValueAsString(ackData);

            messagingTemplate.convertAndSendToUser(senderId, "/queue/ack", content);
            messagingTemplate.convertAndSendToUser(receiverId, "/queue/messages", chatMessage);

            log.debug("[CHAT] 消息已转发: sender={}, receiver={}, msgId={}", senderId, receiverId, curID);
        } catch (JsonProcessingException e) {
            log.error("ACK 序列化失败", e);
        }
    }
}
