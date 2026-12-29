package com.zhilin.community.mapper;

import com.zhilin.community.pojo.database.Post;
import com.zhilin.community.pojo.response.PostResponse;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.time.Instant;
import java.util.List;

@Mapper
public interface PostMapper {

    List<PostResponse> selectPostsList(@Param("nickname") String nickname,
                                       @Param("content") String content,
                                       @Param("startTime") Instant startTime,
                                       @Param("endTime") Instant endTime,
                                       @Param("viewerId") Integer viewerId);

    List<PostResponse> selectFollowedPosts(Integer userId);

    List<PostResponse> selectHotPosts(Integer userId);

    PostResponse selectPostByIdWithViewer(@Param("postId") Integer postId, @Param("viewerId") Integer viewerId);

    default PostResponse selectPostById(Integer postId) {
        return selectPostByIdWithViewer(postId, null);
    }

    void insertPost(Post post);

    @Select("SELECT COUNT(*) FROM posts WHERE user_id IN " +
            "(SELECT followed_id FROM userfollows WHERE follower_id = #{userId})")
    Long countFollowedPosts(Integer userId);

    @Select("SELECT COUNT(*) FROM posts")
    Integer countPosts();

    @Update("UPDATE posts SET likes = GREATEST(0, CAST(likes AS SIGNED) + #{delta}) WHERE post_id = #{postId}")
    void updateLikeCount(Integer delta, Integer postId);

    @Update("UPDATE posts SET stars = GREATEST(0, CAST(stars AS SIGNED) + #{delta}) WHERE post_id = #{postId}")
    void updateStarCount(Integer delta, Integer postId);

    List<PostResponse> selectPostsListByUserId(@Param("userId") Integer userId, @Param("viewerId") Integer viewerId);

    List<PostResponse> selectCollectionsPostList(@Param("userId") Integer userId, @Param("viewerId") Integer viewerId);
}
