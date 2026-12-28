package com.zhilin.community.service;

import com.zhilin.community.mapper.ChatSessionMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RelationService {
    private final ChatSessionMapper sessionMapper;
    private final FollowService followService;

    public List<Long> getFriendIds(Long userId) {
        return sessionMapper.selectContactIdsByUserId(userId);
    }

    @Transactional
    public void setFollowing(int followerId, int followedId) {
        if (followerId == followedId) {
            return;
        }
        int inserted = followService.addFollowData(followerId, followedId);
        if (inserted > 0) {
            followService.updateFollowing(followerId, 1);
            followService.updateFans(followedId, 1);
        }
    }

    @Transactional
    public void cancelFollowing(int followerId, int followedId) {
        int removed = followService.removeFollowData(followerId, followedId);
        if (removed > 0) {
            followService.updateFollowing(followerId, -1);
            followService.updateFans(followedId, -1);
        }
    }
}
