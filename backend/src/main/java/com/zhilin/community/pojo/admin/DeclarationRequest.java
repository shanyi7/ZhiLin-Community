package com.zhilin.community.pojo.admin;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class DeclarationRequest {
    @NotBlank(message = "公告标题不能为空")
    @Size(max = 50, message = "公告标题不能超过50个字符")
    private String title;

    @NotBlank(message = "公告内容不能为空")
    @Size(max = 255, message = "公告内容不能超过255个字符")
    private String content;

    @Pattern(regexp = "^(system|security)$", message = "公告类型仅支持 system 或 security")
    private String noticeType = "system";
}
