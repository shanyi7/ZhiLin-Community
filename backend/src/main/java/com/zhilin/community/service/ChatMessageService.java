package com.zhilin.community.service;

import com.zhilin.community.mapper.ChatMessageMapper;
import com.zhilin.community.pojo.database.ChatMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ChatMessageService {
    private final ChatMessageMapper messageMapper;
    private final ChatSessionService sessionService;

    @Transactional
    public Long saveMessage(ChatMessage message) {
        String senderSessionId = message.getSenderId() + "_" + message.getReceiverId();
        String receiverSessionId = message.getReceiverId() + "_" + message.getSenderId();
        message.setSessionId(senderSessionId);

        messageMapper.insertMessage(message);

        sessionService.upsertSession(senderSessionId, message.getSenderId(), message.getReceiverId(),
                message.getContent(), message.getTimestamp(), 0);
        sessionService.upsertSession(receiverSessionId, message.getReceiverId(), message.getSenderId(),
                message.getContent(), message.getTimestamp(), 1);
        return message.getId();
    }

    public List<ChatMessage> getMessageHistory(Long userId, Long contactId, LocalDateTime beforeTime, int size) {
        if (beforeTime == null) {
            beforeTime = LocalDateTime.now();
        }
        return messageMapper.selectMessagesBeforeTime(userId, contactId, beforeTime, size);
    }

    @Transactional
    public void batchMarkRead(Long userId, Long contactId) {
        int count = messageMapper.markMessagesRead(userId, contactId);
        if (count > 0) {
            sessionService.updateSessionRead(generateSessionId(userId, contactId), -count);
        }
    }

    private String generateSessionId(Long user1, Long user2) {
        return user1 + "_" + user2;
    }
}
