package com.zhilin.community.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class PresenceService {

    private static final Duration PRESENCE_TTL = Duration.ofMinutes(5);
    private static final String PRESENCE_KEY_PREFIX = "presence:user:";
    private static final long TOUCH_THROTTLE_MILLIS = 60_000L;
    private static final int MAX_TOUCH_CACHE_SIZE = 10_000;

    private final RelationService relationService;
    private final RedisTemplate<String, Object> redisTemplate;
    private final SimpMessagingTemplate messagingTemplate;
    private final ConcurrentHashMap<Long, Long> lastTouchMap = new ConcurrentHashMap<>();

    public void updatePresence(Long userId, boolean online) {
        if (userId == null) {
            return;
        }
        String key = PRESENCE_KEY_PREFIX + userId;
        if (online) {
            boolean wasOnline = Boolean.TRUE.equals(redisTemplate.hasKey(key));
            redisTemplate.opsForValue().set(key, "online", PRESENCE_TTL);
            recordTouch(userId, System.currentTimeMillis());
            if (!wasOnline) {
                notifyFriendsPresence(userId, true);
            }
        } else {
            redisTemplate.delete(key);
            lastTouchMap.remove(userId);
            notifyFriendsPresence(userId, false);
        }
    }

    public void refreshPresence(Long userId) {
        updatePresence(userId, true);
    }

    public void touchPresence(Long userId) {
        if (userId == null) {
            return;
        }
        long now = System.currentTimeMillis();
        Long lastTouch = lastTouchMap.get(userId);
        if (lastTouch != null && (now - lastTouch) < TOUCH_THROTTLE_MILLIS) {
            return;
        }
        try {
            updatePresence(userId, true);
        } catch (Exception e) {
            log.debug("自动续期用户 {} 在线状态失败: {}", userId, e.getMessage());
        }
    }

    public Map<Long, Boolean> getBulkPresence(List<Long> userIds) {
        return userIds.stream().distinct().collect(Collectors.toMap(
                userId -> userId,
                userId -> Boolean.TRUE.equals(redisTemplate.hasKey(PRESENCE_KEY_PREFIX + userId))
        ));
    }

    private void recordTouch(Long userId, long now) {
        if (lastTouchMap.size() > MAX_TOUCH_CACHE_SIZE) {
            long expireBefore = now - PRESENCE_TTL.toMillis();
            lastTouchMap.entrySet().removeIf(entry -> entry.getValue() < expireBefore);
        }
        lastTouchMap.put(userId, now);
    }

    private void notifyFriendsPresence(Long userId, boolean online) {
        List<Long> friendIds = relationService.getFriendIds(userId);
        if (friendIds == null || friendIds.isEmpty()) {
            return;
        }
        friendIds.forEach(friendId -> notifyUserPresence(friendId, userId, online));
        log.debug("用户 {} 在线状态变更: {}, 通知好友数: {}", userId, online ? "online" : "offline", friendIds.size());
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
