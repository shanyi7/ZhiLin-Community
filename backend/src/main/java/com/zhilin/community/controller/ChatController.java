package com.zhilin.community.controller;

import com.zhilin.community.pojo.database.ChatMessage;
import com.zhilin.community.pojo.message.MessageRequest;
import com.zhilin.community.service.ChatMessageService;
import com.zhilin.community.service.ChatPermissionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.util.StringUtils;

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
    private ChatPermissionService chatPermissionService;
    @Autowired
    private SimpMessagingTemplate messagingTemplate;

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
        if (principal == null || messageRequest == null || messageRequest.getReceiverId() == null) {
            return;
        }
        if (!StringUtils.hasText(messageRequest.getContent())) {
            return;
        }
        // 防水平越权：STOMP 会话已通过 JWT 认证，强制取 Principal 作为发送者ID，禁止未认证帧或给自己发消息
        Integer senderIdInt = Integer.valueOf(principal.getName());
        if (senderIdInt.equals(messageRequest.getReceiverId())) {
            return;
        }

        MessageRequest.MessageType msgType = messageRequest.getMessageType() != null
                ? messageRequest.getMessageType()
                : MessageRequest.MessageType.TEXT;
        if (chatPermissionService != null) {
            String blockReason = chatPermissionService.checkSendAllowed(senderIdInt, messageRequest.getReceiverId(), msgType);
            if (blockReason != null) {
                Map<String, Object> blockedAck = new HashMap<>();
                blockedAck.put("tempId", messageRequest.getTempId());
                blockedAck.put("status", "blocked");
                blockedAck.put("reason", blockReason);
                blockedAck.put("sessionId", senderIdInt + "_" + messageRequest.getReceiverId());
                messagingTemplate.convertAndSendToUser(senderIdInt.toString(), "/queue/ack", blockedAck);
                log.debug("[CHAT] 私信被规则拦截: sender={}, receiver={}, reason={}",
                        senderIdInt, messageRequest.getReceiverId(), blockReason);
                return;
            }
        }

        ChatMessage chatMessage = buildChatMessage(messageRequest, senderIdInt);

        Long curID = chatService.saveMessage(chatMessage);
        chatMessage.setId(curID);

        Map<String, Object> ackData = new HashMap<>();
        ackData.put("tempId", messageRequest.getTempId());
        ackData.put("status", "delivered");
        ackData.put("sessionId", chatMessage.getSessionId());
        ackData.put("messageId", curID);

        String senderId = senderIdInt.toString();
        String receiverId = messageRequest.getReceiverId().toString();

        // 直接发送 Map 由 Jackson 统一序列化一次，避免 String 二次转义编码
        messagingTemplate.convertAndSendToUser(senderId, "/queue/ack", ackData);
        messagingTemplate.convertAndSendToUser(receiverId, "/queue/messages", chatMessage);

        log.debug("[CHAT] 消息已转发: sender={}, receiver={}, msgId={}", senderId, receiverId, curID);
    }
}
