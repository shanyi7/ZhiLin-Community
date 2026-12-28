package com.zhilin.community.security;

public record AuthUser(Integer userId, String chatNumber, String role) {
    public boolean isAdmin() {
        return "admin".equals(role);
    }
}
