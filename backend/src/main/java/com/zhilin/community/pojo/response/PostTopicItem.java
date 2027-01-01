package com.zhilin.community.pojo.response;

import lombok.Data;

/**
 * 批量装配帖子所属话题的中间映射项
 */
@Data
public class PostTopicItem {
    private Integer postId;
    private Integer topicId;
    private String name;
    private Boolean isOfficial;
    private Boolean isPinned;
}
