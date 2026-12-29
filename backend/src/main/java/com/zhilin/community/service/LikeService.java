package com.zhilin.community.service;

import com.zhilin.community.exception.BusinessException;
import com.zhilin.community.mapper.CommentsMapper;
import com.zhilin.community.mapper.LikesMapper;
import com.zhilin.community.mapper.PostMapper;
import com.zhilin.community.mapper.RepliesMapper;
import com.zhilin.community.pojo.database.Likes;
import com.zhilin.community.pojo.database.Notification;
import com.zhilin.community.pojo.database.Star;
import com.zhilin.community.pojo.response.LikeResponse;
import com.zhilin.community.pojo.response.PostResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class LikeService {

    private final PostMapper postMapper;
    private final CommentsMapper commentsMapper;
    private final RepliesMapper repliesMapper;
    private final LikesMapper likesMapper;
    private final NotificationService notificationService;

    @Transactional
    public LikeResponse toggleLike(Integer userId, String targetType, Integer targetId, String action) {
        if ("like".equals(action)) {
            Integer authorId = resolveAuthorId(targetType, targetId);
            if (authorId == null) {
                throw new BusinessException("TARGET_NOT_FOUND", "点赞目标不存在或已被删除");
            }
            int inserted = likesMapper.insertLikes(new Likes(userId, targetType, targetId, Instant.now()));
            if (inserted > 0) {
                updateLikeCount(targetType, targetId, 1);
                sendLikeNotification(targetType, targetId, userId, authorId);
            }
            int likeCount = likesMapper.countLikes(targetType, targetId);
            return new LikeResponse(true, likeCount);
        } else {
            int deleted = likesMapper.deleteLikes(userId, targetType, targetId);
            if (deleted > 0) {
                updateLikeCount(targetType, targetId, -1);
            }
            int likeCount = likesMapper.countLikes(targetType, targetId);
            return new LikeResponse(false, likeCount);
        }
    }

    private void updateLikeCount(String targetType, Integer targetId, Integer delta) {
        switch (targetType) {
            case "post" -> postMapper.updateLikeCount(delta, targetId);
            case "comment" -> commentsMapper.updateLikeCount(delta, targetId);
            case "reply" -> repliesMapper.updateLikeCount(delta, targetId);
            default -> {
            }
        }
    }

    private void sendLikeNotification(String targetType, Integer targetId, Integer triggerUserId, Integer authorId) {
        if (authorId == null || authorId.equals(triggerUserId)) {
            return;
        }
        Notification notification = new Notification();
        notification.setUserId(authorId);
        notification.setTriggerUserId(triggerUserId);
        notification.setTargetType(targetType);
        notification.setTargetId(targetId);
        notification.setActionType("like");
        notification.setIsRead(0);
        notification.setCreateTime(Instant.now());
        notificationService.notify(notification);
    }

    private Integer resolveAuthorId(String targetType, Integer targetId) {
        return switch (targetType) {
            case "post" -> {
                PostResponse post = postMapper.selectPostById(targetId);
                yield post != null ? post.getUserId() : null;
            }
            case "comment" -> commentsMapper.getAuthorByCommentId(targetId);
            case "reply" -> repliesMapper.getAuthorByReplyId(targetId);
            default -> null;
        };
    }

    @Transactional
    public void toggleStar(Integer userId, Integer postId, String action) {
        // 数据库 stars 表已有 after_star_insert / after_star_delete 触发器自动同步 posts.stars
        if ("star".equals(action)) {
            if (postMapper.selectPostById(postId) == null) {
                throw new BusinessException("POST_NOT_FOUND", "帖子不存在或已被删除");
            }
            likesMapper.insertStars(new Star(userId, postId, Instant.now()));
        } else {
            likesMapper.deleteStars(userId, postId);
        }
    }
}
