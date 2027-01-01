package com.zhilin.community.pojo.response;

import lombok.Data;

/**
 * 批量装配帖子好友点赞提醒的中间映射项
 */
@Data
public class PostFriendLikeItem {
    private Integer postId;
    private Integer userId;
    private String chatNumber;
    private String nickname;
    private String avatarUrl;
    private Boolean isMutual;
}
