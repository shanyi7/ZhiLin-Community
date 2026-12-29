package com.zhilin.community.service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.zhilin.community.exception.BusinessException;
import com.zhilin.community.mapper.CommentsMapper;
import com.zhilin.community.mapper.PostMapper;
import com.zhilin.community.mapper.RepliesMapper;
import com.zhilin.community.pojo.response.CommentsResponse;
import com.zhilin.community.pojo.create.NewReplies;
import com.zhilin.community.pojo.response.PostResponse;
import com.zhilin.community.pojo.response.RemarksResponse;
import com.zhilin.community.pojo.response.RepliesResponse;
import com.zhilin.community.pojo.database.Comments;
import com.zhilin.community.pojo.database.Notification;
import com.zhilin.community.pojo.database.Replies;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class CommentsService {
    private static final int MAX_NOTIFY_CONTENT_LEN = 480;

    @Autowired
    PostMapper postMapper;
    @Autowired
    CommentsMapper commentsMapper;
    @Autowired
    RepliesMapper repliesMapper;
    @Autowired
    NotificationService notificationService;

    private String truncateForNotify(String content) {
        if (content == null) return "";
        return content.length() <= MAX_NOTIFY_CONTENT_LEN
                ? content
                : content.substring(0, MAX_NOTIFY_CONTENT_LEN) + "...";
    }

    public PageInfo<RemarksResponse> getRemarksList(Integer pageNum, Integer pageSize,
                                                    String nickname, String kind, Integer postId, String content) {
        PageHelper.startPage(pageNum, pageSize);
        List<RemarksResponse> remarks = commentsMapper.selectAllCommentsAndReplies(nickname, kind, postId, content);
        return new PageInfo<>(remarks);
    }


    public PageInfo<CommentsResponse> getCommentsList(Integer userId, Integer postId, Integer page, Integer pageSize) {
        PageHelper.startPage(page, pageSize);
        List<CommentsResponse> comments = commentsMapper.getCommentsByPostId(userId, postId);
        return new PageInfo<>(comments);
    }

    public PageInfo<RepliesResponse> getRepliesList(Integer userId, Integer commentId, Integer page, Integer pageSize) {
        PageHelper.startPage(page, pageSize);
        List<RepliesResponse> replies = commentsMapper.getRepliesByCommentId(userId, commentId);
        return new PageInfo<>(replies);
    }

    @Transactional
    public void insertComment(Integer userId, Integer postId, String content) {
        PostResponse post = postMapper.selectPostById(postId);
        if (post == null || post.getUserId() == null) {
            throw new BusinessException("POST_NOT_FOUND", "帖子不存在或已被删除");
        }
        Integer authorId = post.getUserId();

        Comments comments = new Comments();
        comments.setUserId(userId);
        comments.setPostId(postId);
        comments.setContent(content);
        comments.setReleaseDate(Instant.now());
        comments.setLikes(0);
        comments.setReplies(0);

        commentsMapper.insertComment(comments);
        commentsMapper.updateCommentsCount(postId);

        if (!authorId.equals(userId)) {
            Notification notification = new Notification();
            notification.setUserId(authorId);
            notification.setTriggerUserId(userId);
            notification.setTargetType("post");
            notification.setTargetId(postId);
            notification.setActionType("comment");
            notification.setContent(truncateForNotify(content));
            notification.setIsRead(0);
            notification.setCreateTime(Instant.now());
            notificationService.notify(notification);
        }
    }

    @Transactional
    public void insertReplies(NewReplies reply) {
        Integer commentAuthorId = commentsMapper.getAuthorByCommentId(reply.getCommentId());
        Integer actualPostId = commentsMapper.getPostIdByCommentId(reply.getCommentId());
        if (commentAuthorId == null || actualPostId == null) {
            throw new BusinessException("COMMENT_NOT_FOUND", "父评论不存在或已被删除");
        }

        // 若是二级楼中楼回复，优先通知被回复者，并强制归属到父评论所在帖子
        Integer notifyTargetUserId = commentAuthorId;
        if (reply.getParentRelyId() != null) {
            Integer parentReplyAuthorId = repliesMapper.getAuthorByReplyId(reply.getParentRelyId());
            if (parentReplyAuthorId != null) {
                notifyTargetUserId = parentReplyAuthorId;
            }
        }

        Replies replies = new Replies();
        replies.setUserId(reply.getUserId());
        replies.setPostId(actualPostId);
        replies.setParentCommentId(reply.getCommentId());
        replies.setContent(reply.getContent());
        replies.setReleaseDate(Instant.now());
        replies.setLikes(0);
        if (reply.getParentRelyId() != null) {
            replies.setParentRelyId(reply.getParentRelyId());
        }

        commentsMapper.insertReplies(replies);
        commentsMapper.updateRepliesCount(reply.getCommentId());
        commentsMapper.updateCommentsCount(actualPostId);

        if (!notifyTargetUserId.equals(reply.getUserId())) {
            Notification notification = new Notification();
            notification.setUserId(notifyTargetUserId);
            notification.setTriggerUserId(reply.getUserId());
            notification.setTargetType("comment");
            notification.setTargetId(reply.getCommentId());
            notification.setActionType("reply");
            notification.setContent(truncateForNotify(reply.getContent()));
            notification.setIsRead(0);
            notification.setCreateTime(Instant.now());
            notificationService.notify(notification);
        }
    }
}
