package com.zhilin.community.mapper;

import com.zhilin.community.pojo.database.ChatSession;
import org.apache.ibatis.annotations.*;

import java.time.Instant;
import java.util.List;

@Mapper
public interface ChatSessionMapper {
    @Insert("INSERT INTO chat_session(id, user_id, contact_id, last_message, unread_count, last_active_time) " +
            "VALUES (#{sessionId}, #{userId}, #{contactId}, #{content}, GREATEST(0, #{delta}), #{timestamp}) " +
            "ON DUPLICATE KEY UPDATE " +
            "last_message = #{content}, " +
            "last_active_time = #{timestamp}, " +
            "unread_count = GREATEST(0, unread_count + #{delta})")
    void upsertSession(@Param("sessionId") String sessionId,
                       @Param("userId") Integer userId,
                       @Param("contactId") Integer contactId,
                       @Param("content") String content,
                       @Param("timestamp") Instant timestamp,
                       @Param("delta") int delta);

    @Update("UPDATE chat_session SET " +
            "last_message = #{content}, " +
            "last_active_time = #{timestamp}, " +
            "unread_count = GREATEST(0, unread_count + #{delta}) " +
            "WHERE id = #{sessionId}")
    void updateSession(@Param("sessionId") String sessionId,
                       @Param("content") String content,
                       @Param("timestamp") Instant timestamp,
                       @Param("delta") int delta);

    @Update("UPDATE chat_session SET " +
            "unread_count = GREATEST(0, unread_count + #{delta}) " +
            "WHERE id = #{sessionId}")
    void updateSessionRead(@Param("sessionId") String sessionId, @Param("delta") int delta);

    @Update("UPDATE chat_session SET unread_count = 0 WHERE id = #{sessionId}")
    void resetUnreadCount(@Param("sessionId") String sessionId);

    @Select("SELECT cs.*, " +
            "i.avatar_url AS contact_avatar_url, " +
            "i.nickname AS contact_nickname, " +
            "u.chat_number AS contact_chat_number, " +
            "IF(f_out.follower_id IS NOT NULL, 1, 0) AS is_following, " +
            "IF(f_in.follower_id IS NOT NULL, 1, 0) AS is_followed_by, " +
            "IF(f_out.follower_id IS NOT NULL AND f_in.follower_id IS NOT NULL, 1, 0) AS is_mutual " +
            "FROM chat_session cs " +
            "LEFT JOIN users u ON cs.contact_id = u.user_id " +
            "LEFT JOIN information i ON cs.contact_id = i.user_id " +
            "LEFT JOIN userfollows f_out ON f_out.follower_id = cs.user_id AND f_out.followed_id = cs.contact_id " +
            "LEFT JOIN userfollows f_in ON f_in.follower_id = cs.contact_id AND f_in.followed_id = cs.user_id " +
            "WHERE cs.user_id = #{userId} ORDER BY cs.last_active_time DESC")
    @Results({
            @Result(property = "id", column = "id"),
            @Result(property = "userId", column = "user_id"),
            @Result(property = "contactId", column = "contact_id"),
            @Result(property = "lastMessage", column = "last_message"),
            @Result(property = "unreadCount", column = "unread_count"),
            @Result(property = "lastActiveTime", column = "last_active_time"),
            @Result(property = "contactAvatarUrl", column = "contact_avatar_url"),
            @Result(property = "contactNickname", column = "contact_nickname"),
            @Result(property = "contactChatNumber", column = "contact_chat_number"),
            @Result(property = "isFollowing", column = "is_following", javaType = Boolean.class),
            @Result(property = "isFollowedBy", column = "is_followed_by", javaType = Boolean.class),
            @Result(property = "isMutual", column = "is_mutual", javaType = Boolean.class)
    })
    List<ChatSession> selectUserSessions(Long userId);

    @Insert("INSERT INTO chat_session(id, user_id, contact_id, last_message, unread_count, last_active_time) " +
            "VALUES (#{id}, #{userId}, #{contactId}, #{lastMessage}, #{unreadCount}, #{lastActiveTime})")
    boolean insertChatSession(ChatSession chatSession);

    @Select("SELECT * FROM chat_session WHERE id = #{sessionId}")
    ChatSession selectChatSession(@Param("sessionId") String sessionId);

    @Delete("DELETE FROM chat_session WHERE id = #{sessionId} AND user_id = #{userId}")
    int deleteUserSession(@Param("sessionId") String sessionId, @Param("userId") Integer userId);

    @Select("SELECT contact_id FROM chat_session WHERE user_id = #{userId}")
    List<Long> selectContactIdsByUserId(@Param("userId") Long userId);
}
