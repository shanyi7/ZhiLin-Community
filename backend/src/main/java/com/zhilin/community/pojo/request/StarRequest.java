package com.zhilin.community.pojo.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class StarRequest {
    private Integer userId;

    @NotNull(message = "帖子ID不能为空")
    private Integer postId;

    @NotBlank(message = "操作类型不能为空")
    @Pattern(regexp = "^(star|unstar)$", message = "不支持的收藏操作类型")
    private String action;
}
