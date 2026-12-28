package com.zhilin.community.pojo.admin;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;

@Data
public class AdminUserInfoUpdateRequest {
    @NotBlank(message = "昵称不能为空")
    @Size(min = 1, max = 50, message = "昵称长度需在1-50个字符之间")
    private String nickname;

    @Size(max = 255, message = "头像地址不能超过255个字符")
    private String avatarUrl;

    @Pattern(regexp = "^(male|female|unknown)?$", message = "性别值不合法")
    private String gender;

    @Pattern(regexp = "^$|^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phoneNumber;

    @Email(message = "邮箱格式不正确")
    @Size(max = 100, message = "邮箱长度不能超过100个字符")
    private String email;

    private LocalDate birthday;

    @Size(max = 255, message = "简介不能超过255个字符")
    private String briefing;

    @Size(max = 50, message = "地区不能超过50个字符")
    private String district;

    @Size(max = 50, message = "所属社区不能超过50个字符")
    private String community;

    @Size(max = 100, message = "详细地址不能超过100个字符")
    private String address;
}
