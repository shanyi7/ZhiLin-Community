package com.zhilin.community.pojo.login;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/*前端界面所需共享用户信息*/
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserInfo {
    private Integer userId;         //用户ID
    private String chatNumber;      //社区账号
    private String nickname;        //用户昵称
    private String avatarUrl;       //头像url
    private String coverUrl;        //主页封面url
    private String role;            //用户角色

    public UserInfo(Integer userId, String chatNumber, String nickname, String avatarUrl, String role) {
        this(userId, chatNumber, nickname, avatarUrl, null, role);
    }
}
