package com.zhilin.community.pojo.admin;

import lombok.Data;

import java.time.LocalDate;

@Data
public class AdminUserInfoVO {
    private Integer infoId;
    private Integer userId;
    private String chatNumber;
    private String role;
    private String nickname;
    private String avatarUrl;
    private String gender;
    private String briefing;
    private LocalDate birthday;
    private String phoneNumber;
    private String email;
    private String district;
    private String community;
    private String address;
}
