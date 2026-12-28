package com.zhilin.community.pojo.reset;

import lombok.Data;

@Data
public class ResetRequest {
    private String chatNumber;
    private String passwordHash;
    private String resetToken;
}
