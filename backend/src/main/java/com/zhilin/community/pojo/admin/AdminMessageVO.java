package com.zhilin.community.pojo.admin;

import lombok.Data;

import java.time.Instant;

@Data
public class AdminMessageVO {
    private Long id;
    private String sessionId;
    private Integer senderId;
    private String senderChatNumber;
    private String senderNickname;
    private Integer receiverId;
    private String receiverChatNumber;
    private String receiverNickname;
    private String content;
    private String messageType;
    private String status;
    private Instant timestamp;
}
