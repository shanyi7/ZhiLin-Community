package com.zhilin.community.mapper;

import com.zhilin.community.pojo.database.Likes;
import com.zhilin.community.pojo.database.Star;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface LikesMapper {

    @Insert("INSERT IGNORE INTO likes(user_id, target_type, target_id, create_time) " +
            "VALUES(#{userId}, #{targetType}, #{targetId}, #{createTime})")
    int insertLikes(Likes likes);

    @Delete("DELETE FROM likes WHERE user_id = #{userId} AND target_type = #{targetType} AND target_id = #{targetId}")
    int deleteLikes(Integer userId, String targetType, Integer targetId);

    @Select("SELECT count(*) FROM likes WHERE target_type = #{targetType} AND target_id = #{targetId}")
    int countLikes(String targetType, Integer targetId);

    @Insert("INSERT IGNORE INTO stars(user_id, post_id, starred_at) " +
            "VALUES (#{userId}, #{postId}, #{starredAt})")
    int insertStars(Star star);

    @Delete("DELETE FROM stars WHERE user_id = #{userId} AND post_id = #{postId}")
    int deleteStars(Integer userId, Integer postId);
}
