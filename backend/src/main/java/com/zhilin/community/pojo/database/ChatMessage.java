package com.zhilin.community.pojo.database;

import com.zhilin.community.pojo.message.MessageRequest;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
public class ChatMessage {
    private Long id;
    private String sessionId;
    private Integer senderId;
    private Integer receiverId;
    private String content;
    private MessageRequest.MessageType messageType;
    private String status;
    private Instant timestamp;

    @Override
    public String toString() {
        return "ChatMessage{" +
                "id=" + id +
                ", sessionId='" + sessionId + '\'' +
                ", senderId=" + senderId +
                ", receiverId=" + receiverId +
                ", content='" + content + '\'' +
                ", status='" + status + '\'' +
                ", timestamp=" + timestamp +
                '}';
    }
}
