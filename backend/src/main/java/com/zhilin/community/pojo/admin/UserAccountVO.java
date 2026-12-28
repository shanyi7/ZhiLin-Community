package com.zhilin.community.pojo.admin;

import lombok.Data;

import java.time.Instant;

@Data
public class UserAccountVO {
    private Integer userId;
    private String chatNumber;
    private String nickname;
    private String email;
    private String phoneNumber;
    private Instant registerDate;
    private Instant lastLogin;
    private String status;
    private String role;
}
