package com.zhilin.community.pojo.admin;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class AccountStatusRequest {
    @NotBlank(message = "账号状态不能为空")
    @Pattern(regexp = "^(normal|frozen|banned)$", message = "状态仅支持 normal、frozen 或 banned")
    private String status;
}
