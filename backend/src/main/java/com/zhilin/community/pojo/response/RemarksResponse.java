package com.zhilin.community.pojo.response;

import lombok.Data;

import java.time.Instant;

@Data
public class RemarksResponse {
    private Integer id;
    private Integer originId;
    private String kind;
    private String content;
    private Instant releaseDate;
    private Integer likes;

    private Integer userId;
    private String chatNumber;
    private String nickname;

    private Integer postId;
    private Integer parentCommentId;
    private Integer parentReplyId;
}
