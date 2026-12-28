package com.zhilin.community.pojo.database;

import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.List;

@Getter
@Setter
public class Post {
    private Integer postId;
    private String content;
    private List<String> images;
    private Instant releaseDate;
    private Integer likes;
    private Integer comments;
    private Integer stars;
    private Integer userId;
}
