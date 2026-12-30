package com.zhilin.community.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.zhilin.community.mapper.ChatMessageMapper;
import com.zhilin.community.mapper.FollowsMapper;
import com.zhilin.community.mapper.UserMapper;
import com.zhilin.community.pojo.message.ChatPermissionVO;
import com.zhilin.community.pojo.message.MessageRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ChatPermissionServiceTest {

    @Mock
    private FollowsMapper followsMapper;
    @Mock
    private ChatMessageMapper chatMessageMapper;
    @Mock
    private UserMapper userMapper;

    private ChatPermissionService service;

    @BeforeEach
    void setUp() {
        service = new ChatPermissionService(followsMapper, chatMessageMapper, userMapper);
    }

    @Test
    void defaultPolicy_StrangerGetsOneTextGreetingAndNoImagesBeforeReply() {
        when(followsMapper.existsFollow(1, 2)).thenReturn(false);
        when(followsMapper.existsFollow(2, 1)).thenReturn(false);
        when(chatMessageMapper.countMessagesBetween(1, 2)).thenReturn(0);
        when(chatMessageMapper.countMessagesBetween(2, 1)).thenReturn(0);
        when(userMapper.getDmPolicyByUserId(2)).thenReturn("all");

        ChatPermissionVO first = service.evaluate(1, 2);
        assertThat(first.isCanSend()).isTrue();
        assertThat(first.isCanSendImage()).isFalse();
        assertThat(service.checkSendAllowed(1, 2, MessageRequest.MessageType.TEXT)).isNull();
        assertThat(service.checkSendAllowed(1, 2, MessageRequest.MessageType.IMAGE)).contains("不支持发送图片");

        // 发完 1 条后对方仍未回复 -> 拦截第 2 条
        when(chatMessageMapper.countMessagesBetween(1, 2)).thenReturn(1);
        ChatPermissionVO second = service.evaluate(1, 2);
        assertThat(second.isCanSend()).isFalse();
        assertThat(service.checkSendAllowed(1, 2, MessageRequest.MessageType.TEXT)).contains("1 条");

        // 对方回复后自动解锁文字与图片
        when(chatMessageMapper.countMessagesBetween(2, 1)).thenReturn(1);
        ChatPermissionVO afterReply = service.evaluate(1, 2);
        assertThat(afterReply.isCanSend()).isTrue();
        assertThat(afterReply.isCanSendImage()).isTrue();
        assertThat(afterReply.getReason()).isNull();
    }

    @Test
    void mutualAndStrictPolicies_EnforceReceiverPreference() {
        when(followsMapper.existsFollow(1, 2)).thenReturn(true);
        when(followsMapper.existsFollow(2, 1)).thenReturn(false);
        when(chatMessageMapper.countMessagesBetween(1, 2)).thenReturn(0);
        when(chatMessageMapper.countMessagesBetween(2, 1)).thenReturn(0);

        when(userMapper.getDmPolicyByUserId(2)).thenReturn("mutual");
        assertThat(service.evaluate(1, 2).isCanSend()).isFalse();
        assertThat(service.checkSendAllowed(1, 2, MessageRequest.MessageType.TEXT)).contains("互相关注");

        when(userMapper.getDmPolicyByUserId(2)).thenReturn("following");
        assertThat(service.evaluate(1, 2).isCanSend()).isFalse();
        assertThat(service.checkSendAllowed(1, 2, MessageRequest.MessageType.TEXT)).contains("关注的人");

        when(userMapper.getDmPolicyByUserId(2)).thenReturn("none");
        assertThat(service.evaluate(1, 2).isCanSend()).isFalse();
        assertThat(service.checkSendAllowed(1, 2, MessageRequest.MessageType.TEXT)).contains("关闭私信");

        // 双方互关后，mutual 策略允许畅聊
        when(followsMapper.existsFollow(2, 1)).thenReturn(true);
        when(userMapper.getDmPolicyByUserId(2)).thenReturn("mutual");
        ChatPermissionVO mutualAllowed = service.evaluate(1, 2);
        assertThat(mutualAllowed.isCanSend()).isTrue();
        assertThat(mutualAllowed.isCanSendImage()).isTrue();
        assertThat(mutualAllowed.getIsMutual()).isTrue();
        assertThat(mutualAllowed.getIsFollowing()).isTrue();
        assertThat(mutualAllowed.getIsFollowedBy()).isTrue();
    }

    @Test
    void jsonSerialization_PreservesIsPrefixForRelationFlags() throws Exception {
        ChatPermissionVO vo = ChatPermissionVO.builder()
                .canSend(true)
                .canSendImage(true)
                .isMutual(true)
                .isFollowing(true)
                .isFollowedBy(true)
                .build();
        String json = new ObjectMapper().writeValueAsString(vo);
        assertThat(json).contains("\"isMutual\":true");
        assertThat(json).contains("\"isFollowing\":true");
        assertThat(json).contains("\"isFollowedBy\":true");
    }
}
