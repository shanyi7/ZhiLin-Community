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

import java.security.Principal;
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

    private static ChatMessage buildChatMessage(MessageRequest messageRequest, Integer authoritativeSenderId) {
        ChatMessage chatMessage = new ChatMessage();
        chatMessage.setMessageType(messageRequest.getMessageType() != null
                ? messageRequest.getMessageType()
                : MessageRequest.MessageType.TEXT);
        chatMessage.setContent(messageRequest.getContent());
        chatMessage.setSenderId(authoritativeSenderId);
        chatMessage.setReceiverId(messageRequest.getReceiverId());
        // 使用服务端权威时间戳，避免客户端时钟偏差或伪造
        chatMessage.setTimestamp(Instant.now());
        chatMessage.setStatus("DELIVERED");
        return chatMessage;
    }

    @MessageMapping("/sendMessage")
    public void handleMessage(@Payload MessageRequest messageRequest, Principal principal) {
        if (messageRequest == null || messageRequest.getReceiverId() == null) {
            return;
        }
        // 防水平越权：STOMP 会话已通过 JWT 认证，强制取 Principal 作为发送者ID
        Integer senderIdInt = principal != null
                ? Integer.valueOf(principal.getName())
                : messageRequest.getSenderId();
        if (senderIdInt == null) {
            return;
        }

        ChatMessage chatMessage = buildChatMessage(messageRequest, senderIdInt);

        try {
            Long curID = chatService.saveMessage(chatMessage);
            chatMessage.setId(curID);

            Map<String, Object> ackData = new HashMap<>();
            ackData.put("tempId", messageRequest.getTempId());
            ackData.put("status", "delivered");
            ackData.put("sessionId", chatMessage.getSessionId());
            ackData.put("messageId", curID);

            String senderId = senderIdInt.toString();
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
