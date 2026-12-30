package com.zhilin.community.pojo.database;

import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
public class ChatSession {
    private String id;
    private Integer userId;
    private Integer contactId;
    private String lastMessage;
    private Integer unreadCount;
    private Instant lastActiveTime;
    private String contactAvatarUrl;
    private String contactNickname;
    private String contactChatNumber;
    private Boolean isFollowing;
    private Boolean isFollowedBy;
    private Boolean isMutual;
}
