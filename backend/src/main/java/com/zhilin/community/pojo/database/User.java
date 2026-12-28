package com.zhilin.community.pojo.database;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
public class User {
    private Integer userId;
    private String chatNumber;
    @JsonIgnore
    private String passwordHash;
    private Instant registerDate;
    private Instant lastLogin;
    private String status;
    private String role;

    @Override
    public String toString() {
        return "User{" +
                "userId=" + userId +
                ", chatNumber='" + chatNumber + '\'' +
                ", registerDate=" + registerDate +
                ", lastLogin=" + lastLogin +
                ", status='" + status + '\'' +
                ", role='" + role + '\'' +
                '}';
    }
}
