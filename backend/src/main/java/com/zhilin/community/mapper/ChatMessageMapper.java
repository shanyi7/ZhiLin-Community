package com.zhilin.community.mapper;

import com.zhilin.community.pojo.database.ChatMessage;
import org.apache.ibatis.annotations.*;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface ChatMessageMapper {
    @SelectProvider(type = MessageSqlBuilder.class, method = "buildMessageQuery")
    List<ChatMessage> selectMessages(
            @Param("userId") Long userId,
            @Param("contactId") Long contactId,
            @Param("startTime") LocalDateTime startTime
    );

    List<ChatMessage> selectMessagesBeforeTime(
            @Param("userId") Long userId,
            @Param("contactId") Long contactId,
            @Param("beforeTime") Instant beforeTime,
            @Param("pageSize") int pageSize
    );

    @Insert("INSERT INTO chat_message (session_id, sender_id, receiver_id, content, message_type, timestamp, status) " +
            "VALUES (#{sessionId}, #{senderId}, #{receiverId}, #{content}, #{messageType}, #{timestamp}, #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insertMessage(ChatMessage message);

    @Insert("<script>" +
            "INSERT INTO chat_message (session_id, sender_id, receiver_id, content, message_type, timestamp, status) VALUES " +
            "<foreach collection='list' item='msg' separator=','>" +
            "(#{msg.sessionId}, #{msg.senderId}, #{msg.receiverId}, #{msg.content}, #{msg.messageType}, #{msg.timestamp}, #{msg.status})" +
            "</foreach>" +
            "</script>")
    void batchInsert(@Param("list") List<ChatMessage> messages);

    @Update("UPDATE chat_message SET status = 'READ' " +
            "WHERE receiver_id = #{userId} AND sender_id = #{contactId} AND status = 'DELIVERED'")
    int markMessagesRead(@Param("userId") Long userId, @Param("contactId") Long contactId);

    @Select("SELECT COUNT(*) FROM chat_message WHERE sender_id = #{senderId} AND receiver_id = #{receiverId}")
    int countMessagesBetween(@Param("senderId") int senderId, @Param("receiverId") int receiverId);
}
