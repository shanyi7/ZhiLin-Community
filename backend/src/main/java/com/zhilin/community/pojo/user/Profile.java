package com.zhilin.community.pojo.user;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/*用户个人信息卡片显示部分*/
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Profile {
    private Integer userId;         //用户ID
    private String nickname;        //昵称
    private String avatarUrl;       //头像URL
    private String coverUrl;        //主页封面URL
    private String gender;          //性别
    private String briefing;        //简介
    private Boolean isFollowing;    //当前查看者是否已关注该用户
    private Boolean isFollowedBy;   //该用户是否关注了当前查看者
    private Boolean isMutual;       //是否互相关注
}