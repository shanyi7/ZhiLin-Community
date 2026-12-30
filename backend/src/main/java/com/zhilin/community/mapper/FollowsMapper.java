package com.zhilin.community.mapper;

import com.zhilin.community.pojo.follows.FollowingData;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface FollowsMapper {

    List<FollowingData> getFollowingData(@Param("userId") int userId, @Param("viewerId") int viewerId);

    List<FollowingData> getFansData(@Param("userId") int userId, @Param("viewerId") int viewerId);

    @Select("SELECT EXISTS(SELECT 1 FROM userfollows WHERE follower_id = #{followerId} AND followed_id = #{followedId})")
    boolean existsFollow(@Param("followerId") int followerId, @Param("followedId") int followedId);

    int addFollowData(int followerId, int followedId);

    int removeFollowData(int followerId, int followedId);

    void updateFollowing(@Param("followerId") int followerId, @Param("delta") int delta);

    void updateFans(@Param("followedId") int followedId, @Param("delta") int delta);
}
