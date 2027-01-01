package com.zhilin.community.pojo.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.time.Instant;

@Data
public class TopicVO {
    private Integer topicId;
    private String name;
    private String description;
    private Integer creatorId;
    private String creatorNickname;
    private String creatorAvatar;
    private String creatorChatNumber;
    private Integer postCount;
    private Integer viewCount;
    @JsonProperty("isOfficial")
    private Boolean isOfficial;
    @JsonProperty("isPinned")
    private Boolean isPinned;
    private Instant createTime;
}
