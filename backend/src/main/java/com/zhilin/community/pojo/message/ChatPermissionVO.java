package com.zhilin.community.pojo.message;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatPermissionVO {
    private boolean canSend;
    private boolean canSendImage;
    @JsonProperty("isMutual")
    private Boolean isMutual;
    @JsonProperty("isFollowing")
    private Boolean isFollowing;
    @JsonProperty("isFollowedBy")
    private Boolean isFollowedBy;
    private boolean receiverReplied;
    private int sentBeforeReplyCount;
    private int maxBeforeReplyCount;
    private String dmPolicy;
    private String reason;
}
