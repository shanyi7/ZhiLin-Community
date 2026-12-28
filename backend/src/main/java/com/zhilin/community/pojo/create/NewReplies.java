package com.zhilin.community.pojo.create;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class NewReplies {
    private Integer userId;

    @NotNull(message = "帖子ID不能为空")
    private Integer postId;

    @NotNull(message = "评论ID不能为空")
    private Integer commentId;

    @NotBlank(message = "回复内容不能为空")
    @Size(max = 1000, message = "回复内容不能超过1000个字符")
    private String content;

    private Integer parentRelyId;
}
