package com.zhilin.community.pojo.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class LikeRequest {
    private Integer userId;

    @NotBlank(message = "目标类型不能为空")
    @Pattern(regexp = "^(post|comment|reply)$", message = "不支持的点赞目标类型")
    private String targetType;

    @NotNull(message = "目标ID不能为空")
    private Integer targetId;

    @NotBlank(message = "操作类型不能为空")
    @Pattern(regexp = "^(like|unlike)$", message = "不支持的操作类型")
    private String action;
}
