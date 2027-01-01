package com.zhilin.community.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.zhilin.community.exception.BusinessException;
import com.zhilin.community.mapper.TopicMapper;
import com.zhilin.community.pojo.response.FriendLikerVO;
import com.zhilin.community.pojo.response.PostFriendLikeItem;
import com.zhilin.community.pojo.response.PostResponse;
import com.zhilin.community.pojo.response.PostTopicItem;
import com.zhilin.community.pojo.response.TopicVO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TopicServiceTest {

    @Mock
    private TopicMapper topicMapper;

    @InjectMocks
    private TopicService topicService;

    @Test
    void enrichPosts_BatchAttachesTopicsAndTopTwoFriendLikers() {
        PostResponse p1 = new PostResponse();
        p1.setPostId(101);
        PostResponse p2 = new PostResponse();
        p2.setPostId(102);

        PostTopicItem t1 = new PostTopicItem();
        t1.setPostId(101);
        t1.setTopicId(1);
        t1.setName("校园生活");
        t1.setIsOfficial(true);
        when(topicMapper.selectTopicsByPostIds(List.of(101, 102))).thenReturn(List.of(t1));

        PostFriendLikeItem fl1 = new PostFriendLikeItem();
        fl1.setPostId(101);
        fl1.setUserId(6);
        fl1.setChatNumber("9103117485");
        fl1.setNickname("阿七Lion");
        fl1.setIsMutual(true);

        PostFriendLikeItem fl2 = new PostFriendLikeItem();
        fl2.setPostId(101);
        fl2.setUserId(7);
        fl2.setChatNumber("100007");
        fl2.setNickname("善逸不止");
        fl2.setIsMutual(false);

        PostFriendLikeItem fl3 = new PostFriendLikeItem();
        fl3.setPostId(101);
        fl3.setUserId(8);
        fl3.setChatNumber("100008");
        fl3.setNickname("JUL");
        fl3.setIsMutual(false);

        when(topicMapper.selectFriendLikesByPostIds(eq(1), eq(List.of(101, 102))))
                .thenReturn(List.of(fl1, fl2, fl3));

        topicService.enrichPosts(List.of(p1, p2), 1);

        assertThat(p1.getTopic()).isNotNull();
        assertThat(p1.getTopic().getName()).isEqualTo("校园生活");
        assertThat(p1.getTopic().getIsOfficial()).isTrue();
        assertThat(p1.getFriendLikeCount()).isEqualTo(3);
        assertThat(p1.getFriendLikers()).hasSize(2);
        assertThat(p1.getFriendLikers().get(0).getNickname()).isEqualTo("阿七Lion");
        assertThat(p1.getFriendLikers().get(0).getIsMutual()).isTrue();

        assertThat(p2.getTopic()).isNull();
        assertThat(p2.getFriendLikeCount()).isEqualTo(0);
        assertThat(p2.getFriendLikers()).isEmpty();
    }

    @Test
    void enrichPosts_SkipsFriendQueryForGuests() {
        PostResponse p1 = new PostResponse();
        p1.setPostId(101);
        when(topicMapper.selectTopicsByPostIds(anyList())).thenReturn(List.of());

        topicService.enrichPosts(List.of(p1), null);

        verify(topicMapper, never()).selectFriendLikesByPostIds(eq(null), anyList());
        assertThat(p1.getFriendLikers()).isEmpty();
        assertThat(p1.getFriendLikeCount()).isEqualTo(0);
    }

    @Test
    void extractLeadingTopic_ExtractsHashtagAndCleansContent() {
        TopicService.ExtractedTopic result = topicService.extractLeadingTopic("#校园生活# 今天的晚霞太美啦");
        assertThat(result.topicName()).isEqualTo("校园生活");
        assertThat(result.cleanedContent()).isEqualTo("今天的晚霞太美啦");

        TopicService.ExtractedTopic plain = topicService.extractLeadingTopic("普通的一条日常动态");
        assertThat(plain.topicName()).isNull();
        assertThat(plain.cleanedContent()).isEqualTo("普通的一条日常动态");
    }

    @Test
    void findOrCreateTopic_RejectsTooShortName() {
        assertThatThrownBy(() -> topicService.findOrCreateTopic("#a#", null, 1))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("2 到 24");
    }

    @Test
    void topicAndFriendLikerVOs_SerializeIsBooleanPropertiesExact() throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        TopicVO topic = new TopicVO();
        topic.setTopicId(1);
        topic.setName("校园生活");
        topic.setIsOfficial(true);
        topic.setIsPinned(true);

        FriendLikerVO liker = new FriendLikerVO(6, "9103117485", "阿七Lion", null, true);

        String topicJson = mapper.writeValueAsString(topic);
        String likerJson = mapper.writeValueAsString(liker);

        assertThat(topicJson).contains("\"isOfficial\":true");
        assertThat(topicJson).contains("\"isPinned\":true");
        assertThat(likerJson).contains("\"isMutual\":true");
    }
}
