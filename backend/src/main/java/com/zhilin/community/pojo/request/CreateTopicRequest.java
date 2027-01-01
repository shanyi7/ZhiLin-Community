package com.zhilin.community.pojo.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CreateTopicRequest {
    @NotBlank(message = "话题名称不能为空")
    @Size(min = 2, max = 24, message = "话题名称长度需在 2 到 24 个字符之间")
    private String name;

    @Size(max = 200, message = "话题简介不能超过 200 字")
    private String description;
}
