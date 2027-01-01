package com.zhilin.community.pojo.database;

import lombok.Data;

import java.time.Instant;

@Data
public class Topic {
    private Integer topicId;
    private String name;
    private String description;
    private Integer creatorId;
    private Integer postCount;
    private Integer viewCount;
    private Boolean isOfficial;
    private Boolean isPinned;
    private Instant createTime;
}
