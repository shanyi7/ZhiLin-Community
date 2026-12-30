package com.zhilin.community.service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.zhilin.community.mapper.ChatSessionMapper;
import com.zhilin.community.pojo.database.ChatSession;
import com.zhilin.community.pojo.page.PageParam;
import com.zhilin.community.pojo.page.PageResult;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ChatSessionService {
    private final ChatSessionMapper sessionMapper;

    @Transactional
    public void upsertSession(String sessionId, Integer userId, Integer contactId,
                              String content, Instant timestamp, int delta) {
        sessionMapper.upsertSession(sessionId, userId, contactId, content, timestamp, delta);
    }

    @Transactional
    public void updateSession(String sessionId, String content, Instant timestamp, int delta) {
        sessionMapper.updateSession(sessionId, content, timestamp, delta);
    }

    @Transactional
    public void updateSessionRead(String sessionId, int delta) {
        sessionMapper.updateSessionRead(sessionId, delta);
    }

    @Transactional
    public void insertChatSession(ChatSession chatSession) {
        sessionMapper.insertChatSession(chatSession);
    }

    public ChatSession selectChatSession(String sessionId) {
        return sessionMapper.selectChatSession(sessionId);
    }

    public PageResult<ChatSession> getUserSessions(Long userId, PageParam param) {
        param.validate();
        PageHelper.startPage(param.getPageNum(), param.getPageSize());
        List<ChatSession> sessions = sessionMapper.selectUserSessions(userId);
        return PageResult.fromPageInfo(new PageInfo<>(sessions));
    }

    @Transactional
    public void resetUnreadCount(String sessionId) {
        sessionMapper.resetUnreadCount(sessionId);
    }

    @Transactional
    public boolean deleteUserSession(String sessionId, Integer userId) {
        return sessionMapper.deleteUserSession(sessionId, userId) > 0;
    }
}
