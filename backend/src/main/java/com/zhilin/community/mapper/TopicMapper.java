package com.zhilin.community.mapper;

import com.zhilin.community.pojo.database.Topic;
import com.zhilin.community.pojo.response.PostFriendLikeItem;
import com.zhilin.community.pojo.response.PostResponse;
import com.zhilin.community.pojo.response.PostTopicItem;
import com.zhilin.community.pojo.response.TopicVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface TopicMapper {

    List<TopicVO> selectHotTopics(@Param("limit") int limit);

    List<TopicVO> selectTopics(@Param("keyword") String keyword);

    TopicVO selectTopicById(@Param("topicId") Integer topicId);

    TopicVO selectTopicByName(@Param("name") String name);

    int insertTopic(Topic topic);

    int incrementViewCount(@Param("topicId") Integer topicId);

    int bindPostTopic(@Param("postId") Integer postId, @Param("topicId") Integer topicId);

    int recalculateTopicPostCount(@Param("topicId") Integer topicId);

    int recalculateAllTopicPostCounts();

    List<PostTopicItem> selectTopicsByPostIds(@Param("postIds") List<Integer> postIds);

    List<PostResponse> selectPostsByTopicId(@Param("topicId") Integer topicId,
                                            @Param("viewerId") Integer viewerId,
                                            @Param("sort") String sort);

    List<PostFriendLikeItem> selectFriendLikesByPostIds(@Param("viewerId") Integer viewerId,
                                                        @Param("postIds") List<Integer> postIds);
}
