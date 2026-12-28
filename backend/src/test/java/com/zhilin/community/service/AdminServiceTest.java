package com.zhilin.community.service;

import com.zhilin.community.exception.BusinessException;
import com.zhilin.community.mapper.AdminMapper;
import com.zhilin.community.mapper.UserMapper;
import com.zhilin.community.pojo.admin.DeclarationRequest;
import com.zhilin.community.pojo.database.User;
import com.zhilin.community.security.TokenRevocationService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.RedisTemplate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdminServiceTest {

    @Mock
    private AdminMapper adminMapper;
    @Mock
    private UserMapper userMapper;
    @Mock
    private TokenRevocationService tokenRevocationService;
    @Mock
    private RedisTemplate<String, Object> redisTemplate;

    @InjectMocks
    private AdminService adminService;

    @Test
    void updateAccountStatus_ForbidsSelfModification() {
        assertThatThrownBy(() -> adminService.updateAccountStatus(17, 17, "frozen"))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("管理员自身");
    }

    @Test
    void updateAccountStatus_ForbidsModifyingAnotherAdmin() {
        User otherAdmin = new User();
        otherAdmin.setUserId(18);
        otherAdmin.setRole("admin");
        when(userMapper.getUserByID(18)).thenReturn(otherAdmin);

        assertThatThrownBy(() -> adminService.updateAccountStatus(17, 18, "frozen"))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("管理员账号");
    }

    @Test
    void updateAccountStatus_FreezingNormalUserRevokesTokensAndPresence() {
        User normalUser = new User();
        normalUser.setUserId(2);
        normalUser.setRole("user");
        when(userMapper.getUserByID(2)).thenReturn(normalUser);

        adminService.updateAccountStatus(17, 2, "frozen");

        verify(adminMapper).updateUserStatus(2, "frozen");
        verify(tokenRevocationService).revokeAllUserTokens(2);
        verify(redisTemplate).delete("presence:user:2");
    }

    @Test
    void createDeclaration_InsertsAndBroadcastsNotifications() {
        DeclarationRequest req = new DeclarationRequest();
        req.setTitle("系统维护通知");
        req.setContent("今晚凌晨例行维护");
        req.setNoticeType("system");

        when(adminMapper.selectLastInsertId()).thenReturn(99);

        Integer id = adminService.createDeclaration(17, req);

        assertThat(id).isEqualTo(99);
        verify(adminMapper).insertDeclaration(eq("系统维护通知"), eq("今晚凌晨例行维护"), eq("system"), any(), eq(17));
        verify(adminMapper).broadcastDeclarationNotifications(eq(99), eq(17), eq("system"), eq("今晚凌晨例行维护"), any());
    }
}
