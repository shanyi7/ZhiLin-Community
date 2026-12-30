package com.zhilin.community.service;

import com.zhilin.community.mapper.ChatMessageMapper;
import com.zhilin.community.mapper.FollowsMapper;
import com.zhilin.community.mapper.UserMapper;
import com.zhilin.community.pojo.message.ChatPermissionVO;
import com.zhilin.community.pojo.message.MessageRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ChatPermissionService {

    public static final int MAX_MESSAGES_BEFORE_REPLY = 1;

    private final FollowsMapper followsMapper;
    private final ChatMessageMapper chatMessageMapper;
    private final UserMapper userMapper;

    public ChatPermissionVO evaluate(Integer senderId, Integer receiverId) {
        if (senderId == null || receiverId == null || senderId.equals(receiverId)) {
            return ChatPermissionVO.builder()
                    .canSend(false)
                    .canSendImage(false)
                    .maxBeforeReplyCount(MAX_MESSAGES_BEFORE_REPLY)
                    .dmPolicy("none")
                    .reason("无法向当前对象发送私信")
                    .build();
        }

        boolean isFollowing = followsMapper.existsFollow(senderId, receiverId);
        boolean isFollowedBy = followsMapper.existsFollow(receiverId, senderId);
        boolean isMutual = isFollowing && isFollowedBy;

        int sentCount = chatMessageMapper.countMessagesBetween(senderId, receiverId);
        boolean receiverReplied = chatMessageMapper.countMessagesBetween(receiverId, senderId) > 0;

        String rawPolicy = userMapper.getDmPolicyByUserId(receiverId);
        String dmPolicy = (rawPolicy == null || rawPolicy.isBlank()) ? "all" : rawPolicy;

        boolean canSend;
        boolean canSendImage;
        String reason = null;

        switch (dmPolicy) {
            case "none" -> {
                canSend = false;
                canSendImage = false;
                reason = "对方已关闭私信功能";
            }
            case "mutual" -> {
                if (isMutual) {
                    canSend = true;
                    canSendImage = true;
                } else {
                    canSend = false;
                    canSendImage = false;
                    reason = "对方已设置仅互相关注的好友可发送私信";
                }
            }
            case "following" -> {
                if (isFollowedBy) {
                    canSend = true;
                    canSendImage = true;
                } else {
                    canSend = false;
                    canSendImage = false;
                    reason = "对方已设置仅自己关注的人可发送私信";
                }
            }
            default -> {
                // 默认策略 all：互关、对方已关注你、或对方已回复过你 -> 自由畅聊；否则回复前限发 1 条文字消息
                if (isMutual || isFollowedBy || receiverReplied) {
                    canSend = true;
                    canSendImage = true;
                } else if (sentCount >= MAX_MESSAGES_BEFORE_REPLY) {
                    canSend = false;
                    canSendImage = false;
                    reason = "对方尚未回复或关注你，回复前仅可发送 1 条打招呼消息";
                } else {
                    canSend = true;
                    canSendImage = false;
                    reason = "对方尚未回复或关注你，回复前可发送 1 条文字打招呼消息（暂不支持发送图片）";
                }
            }
        }

        return ChatPermissionVO.builder()
                .canSend(canSend)
                .canSendImage(canSendImage)
                .isMutual(isMutual)
                .isFollowing(isFollowing)
                .isFollowedBy(isFollowedBy)
                .receiverReplied(receiverReplied)
                .sentBeforeReplyCount(sentCount)
                .maxBeforeReplyCount(MAX_MESSAGES_BEFORE_REPLY)
                .dmPolicy(dmPolicy)
                .reason(reason)
                .build();
    }

    /**
     * 校验消息是否允许发送；允许时返回 null，被拦截时返回可读提示。
     */
    public String checkSendAllowed(Integer senderId, Integer receiverId, MessageRequest.MessageType messageType) {
        ChatPermissionVO permission = evaluate(senderId, receiverId);
        if (!permission.isCanSend()) {
            return permission.getReason() != null ? permission.getReason() : "当前无法向对方发送私信";
        }
        if (messageType == MessageRequest.MessageType.IMAGE && !permission.isCanSendImage()) {
            return "对方回复或关注你前，暂不支持发送图片";
        }
        return null;
    }
}
