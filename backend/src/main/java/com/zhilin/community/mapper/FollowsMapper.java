package com.zhilin.community.mapper;

import com.zhilin.community.pojo.follows.FollowingData;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface FollowsMapper {

    List<FollowingData> getFollowingData(@Param("userId") int userId, @Param("viewerId") int viewerId);

    List<FollowingData> getFansData(@Param("userId") int userId, @Param("viewerId") int viewerId);

    int addFollowData(int followerId, int followedId);

    int removeFollowData(int followerId, int followedId);

    void updateFollowing(@Param("followerId") int followerId, @Param("delta") int delta);

    void updateFans(@Param("followedId") int followedId, @Param("delta") int delta);
}
