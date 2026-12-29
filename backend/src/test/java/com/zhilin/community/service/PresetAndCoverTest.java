package com.zhilin.community.service;

import com.zhilin.community.controller.UploadController;
import com.zhilin.community.pojo.Result;
import com.zhilin.community.pojo.database.Information;
import com.zhilin.community.pojo.database.User;
import com.zhilin.community.pojo.register.RegisterForm;
import com.zhilin.community.security.AuthUser;
import com.zhilin.community.utils.AliOSSUtils;
import com.zhilin.community.utils.PresetAssets;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PresetAndCoverTest {

    @Mock
    private UserService userService;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private AliOSSUtils aliOSSUtils;

    private RegistrationService registrationService;
    private UploadController uploadController;

    @BeforeEach
    void setUp() {
        registrationService = new RegistrationService(userService, passwordEncoder);
        uploadController = new UploadController(aliOSSUtils, userService);
    }

    @Test
    void registerUserAssignsRandomPresetAvatarAndNullCover() {
        when(userService.checkPhoneExists(anyString())).thenReturn(false);
        when(userService.checkEmail(anyString())).thenReturn(false);
        when(passwordEncoder.encode("Pass1234")).thenReturn("$2a$10$encoded");
        doAnswer(inv -> {
            User u = inv.getArgument(0);
            u.setUserId(42);
            return null;
        }).when(userService).registerUserInfo(any(User.class));

        RegisterForm form = new RegisterForm();
        form.setPhoneNumber("13800138099");
        form.setEmail("newbie@zhiqu.test");
        form.setPassword("Pass1234");
        form.setNickname("知趣测试员");

        registrationService.registerUser(form);

        ArgumentCaptor<Information> infoCaptor = ArgumentCaptor.forClass(Information.class);
        verify(userService).registerRelateInfo(infoCaptor.capture());
        Information saved = infoCaptor.getValue();

        Set<String> allowedPresetUrls = PresetAssets.PRESET_AVATARS.stream()
                .map(m -> m.get("url"))
                .collect(Collectors.toSet());
        assertTrue(allowedPresetUrls.contains(saved.getAvatarUrl()),
                "New user avatar should come from PresetAssets, got: " + saved.getAvatarUrl());
        assertNull(saved.getCoverUrl(), "New user coverUrl should default to null");
    }

    @Test
    void updateUserCoverEnforcesOwnershipAndSupportsReset() {
        AuthUser owner = new AuthUser(1, "100001", "user");
        AuthUser other = new AuthUser(2, "100002", "user");

        Result denied = uploadController.updateUserCover(other, Map.of("coverUrl", "/uploads/presets/covers/cover-02.jpg"), "100001");
        assertEquals(0, denied.getCode());
        verify(userService, never()).updateCoverUrl(any(), any());

        Result unsafe = uploadController.updateUserCover(owner, Map.of("coverUrl", "javascript:alert(1)"), "100001");
        assertEquals(0, unsafe.getCode());

        when(userService.updateCoverUrl("/uploads/presets/covers/cover-03.jpg", "100001")).thenReturn(true);
        Result ok = uploadController.updateUserCover(owner, Map.of("coverUrl", "/uploads/presets/covers/cover-03.jpg"), "100001");
        assertEquals(1, ok.getCode());
        assertEquals("/uploads/presets/covers/cover-03.jpg", ok.getData());

        when(userService.updateCoverUrl(null, "100001")).thenReturn(true);
        Result reset = uploadController.updateUserCover(owner, Map.of("coverUrl", ""), "100001");
        assertEquals(1, reset.getCode());
        assertNull(reset.getData());
    }
}
