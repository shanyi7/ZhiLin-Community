package com.zhilin.community.pojo.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FriendLikerVO {
    private Integer userId;
    private String chatNumber;
    private String nickname;
    private String avatarUrl;
    @JsonProperty("isMutual")
    private Boolean isMutual;
}
