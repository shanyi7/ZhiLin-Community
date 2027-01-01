package com.zhilin.community.interceptor;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.zhilin.community.security.AuthUser;
import com.zhilin.community.security.CurrentUserArgumentResolver;
import com.zhilin.community.security.TokenRevocationService;
import com.zhilin.community.service.PresenceService;
import com.zhilin.community.utils.JwtUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LoginCheckInterceptorTest {

    @Mock
    private TokenRevocationService tokenRevocationService;

    @Mock
    private PresenceService presenceService;

    private LoginCheckInterceptor interceptor;

    @BeforeEach
    void setUp() {
        interceptor = new LoginCheckInterceptor(new ObjectMapper(), tokenRevocationService, presenceService);
    }

    @Test
    void preHandle_RejectsMissingTokenWith401() throws Exception {
        MockHttpServletRequest req = new MockHttpServletRequest("GET", "/posts/followed");
        MockHttpServletResponse res = new MockHttpServletResponse();

        boolean allowed = interceptor.preHandle(req, res, new Object());

        assertThat(allowed).isFalse();
        assertThat(res.getStatus()).isEqualTo(401);
        assertThat(res.getContentAsString()).contains("NOT_LOGIN");
    }

    @Test
    void preHandle_RejectsRevokedTokenWith401() throws Exception {
        String token = JwtUtils.generateJwt(Map.of("id", 2, "chat_number", "100001", "role", "user"));
        when(tokenRevocationService.isRevoked(eq(token), any())).thenReturn(true);

        MockHttpServletRequest req = new MockHttpServletRequest("GET", "/posts/followed");
        req.addHeader("Authorization", "Bearer " + token);
        MockHttpServletResponse res = new MockHttpServletResponse();

        boolean allowed = interceptor.preHandle(req, res, new Object());

        assertThat(allowed).isFalse();
        assertThat(res.getStatus()).isEqualTo(401);
    }

    @Test
    void preHandle_RejectsNonAdminOnAdminEndpointWith403() throws Exception {
        String userToken = JwtUtils.generateJwt(Map.of("id", 2, "chat_number", "100001", "role", "user"));
        when(tokenRevocationService.isRevoked(eq(userToken), any())).thenReturn(false);

        MockHttpServletRequest req = new MockHttpServletRequest("GET", "/admin/dashboard/stats");
        req.addHeader("Authorization", "Bearer " + userToken);
        MockHttpServletResponse res = new MockHttpServletResponse();

        boolean allowed = interceptor.preHandle(req, res, new Object());

        assertThat(allowed).isFalse();
        assertThat(res.getStatus()).isEqualTo(403);
        assertThat(res.getContentAsString()).contains("FORBIDDEN");
    }

    @Test
    void preHandle_AllowsAdminAndPopulatesAuthUser() throws Exception {
        String adminToken = JwtUtils.generateJwt(Map.of("id", 17, "chat_number", "20258422", "role", "admin"));
        when(tokenRevocationService.isRevoked(eq(adminToken), any())).thenReturn(false);

        MockHttpServletRequest req = new MockHttpServletRequest("GET", "/admin/dashboard/stats");
        req.addHeader("Authorization", "Bearer " + adminToken);
        MockHttpServletResponse res = new MockHttpServletResponse();

        boolean allowed = interceptor.preHandle(req, res, new Object());

        assertThat(allowed).isTrue();
        AuthUser authUser = (AuthUser) req.getAttribute(CurrentUserArgumentResolver.AUTH_USER_ATTR);
        assertThat(authUser).isNotNull();
        assertThat(authUser.userId()).isEqualTo(17);
        assertThat(authUser.chatNumber()).isEqualTo("20258422");
        assertThat(authUser.isAdmin()).isTrue();
        verify(presenceService, never()).touchPresence(any());
    }

    @Test
    void preHandle_TouchesPresenceForNormalUserRequests() throws Exception {
        String userToken = JwtUtils.generateJwt(Map.of("id", 2, "chat_number", "9103117485", "role", "user"));
        when(tokenRevocationService.isRevoked(eq(userToken), any())).thenReturn(false);

        MockHttpServletRequest req = new MockHttpServletRequest("PUT", "/user/update-cover/9103117485");
        req.addHeader("Authorization", "Bearer " + userToken);
        MockHttpServletResponse res = new MockHttpServletResponse();

        boolean allowed = interceptor.preHandle(req, res, new Object());

        assertThat(allowed).isTrue();
        verify(presenceService).touchPresence(2L);
    }

    @Test
    void preHandle_SkipsPresenceTouchOnLogoutAndPresenceEndpoints() throws Exception {
        String userToken = JwtUtils.generateJwt(Map.of("id", 2, "chat_number", "9103117485", "role", "user"));
        when(tokenRevocationService.isRevoked(eq(userToken), any())).thenReturn(false);

        MockHttpServletRequest logoutReq = new MockHttpServletRequest("POST", "/logout");
        logoutReq.addHeader("Authorization", "Bearer " + userToken);
        assertThat(interceptor.preHandle(logoutReq, new MockHttpServletResponse(), new Object())).isTrue();

        MockHttpServletRequest presenceReq = new MockHttpServletRequest("PUT", "/presence/2");
        presenceReq.addHeader("Authorization", "Bearer " + userToken);
        assertThat(interceptor.preHandle(presenceReq, new MockHttpServletResponse(), new Object())).isTrue();

        verify(presenceService, never()).touchPresence(any());
    }

    @Test
    void preHandle_AllowsPublicGetTopicsButRequiresAuthForCreate() throws Exception {
        assertThat(interceptor.preHandle(new MockHttpServletRequest("GET", "/topics/hot"),
                new MockHttpServletResponse(), new Object())).isTrue();
        assertThat(interceptor.preHandle(new MockHttpServletRequest("GET", "/topics/1"),
                new MockHttpServletResponse(), new Object())).isTrue();
        assertThat(interceptor.preHandle(new MockHttpServletRequest("GET", "/topics/1/posts"),
                new MockHttpServletResponse(), new Object())).isTrue();

        MockHttpServletResponse createRes = new MockHttpServletResponse();
        assertThat(interceptor.preHandle(new MockHttpServletRequest("POST", "/topics"),
                createRes, new Object())).isFalse();
        assertThat(createRes.getStatus()).isEqualTo(401);
    }
}
