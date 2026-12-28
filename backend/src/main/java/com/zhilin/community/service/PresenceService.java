package com.zhilin.community.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class PresenceService {

    private static final Duration PRESENCE_TTL = Duration.ofMinutes(5);
    private static final String PRESENCE_KEY_PREFIX = "presence:user:";

    private final RelationService relationService;
    private final RedisTemplate<String, Object> redisTemplate;
    private final SimpMessagingTemplate messagingTemplate;

    public void updatePresence(Long userId, boolean online) {
        String key = PRESENCE_KEY_PREFIX + userId;
        if (online) {
            redisTemplate.opsForValue().set(key, "online", PRESENCE_TTL);
        } else {
            redisTemplate.delete(key);
        }
        List<Long> friendIds = relationService.getFriendIds(userId);
        friendIds.forEach(friendId -> notifyUserPresence(friendId, userId, online));
        log.debug("用户 {} 在线状态变更: {}, 通知好友数: {}", userId, online ? "online" : "offline", friendIds.size());
    }

    public void refreshPresence(Long userId) {
        String key = PRESENCE_KEY_PREFIX + userId;
        redisTemplate.opsForValue().set(key, "online", PRESENCE_TTL);
    }

    public Map<Long, Boolean> getBulkPresence(List<Long> userIds) {
        return userIds.stream().distinct().collect(Collectors.toMap(
                userId -> userId,
                userId -> Boolean.TRUE.equals(redisTemplate.hasKey(PRESENCE_KEY_PREFIX + userId))
        ));
    }

    private void notifyUserPresence(Long targetUserId, Long changedUserId, boolean online) {
        messagingTemplate.convertAndSendToUser(
                targetUserId.toString(),
                "/queue/presence",
                Map.of(
                        "userId", changedUserId,
                        "status", online ? "online" : "offline"
                )
        );
    }
}
