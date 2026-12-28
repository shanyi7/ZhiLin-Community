package com.zhilin.community.pojo.admin;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

import java.util.List;

@Data
public class BatchRemarksDeleteRequest {
    @NotEmpty(message = "请至少选择一条评论或回复")
    @Valid
    private List<RemarkItem> items;

    @Data
    public static class RemarkItem {
        @NotBlank(message = "发言类型不能为空")
        @Pattern(regexp = "^(comment|reply)$", message = "类型仅支持 comment 或 reply")
        private String kind;

        @NotNull(message = "目标ID不能为空")
        private Integer originId;
    }
}
