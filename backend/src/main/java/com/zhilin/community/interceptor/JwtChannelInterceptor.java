package com.zhilin.community.interceptor;

import com.zhilin.community.security.TokenRevocationService;
import com.zhilin.community.utils.JwtUtils;
import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.MessageDeliveryException;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.security.Principal;

@Slf4j
@Component
@RequiredArgsConstructor
public class JwtChannelInterceptor implements ChannelInterceptor {

    private final TokenRevocationService tokenRevocationService;

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
        if (accessor != null && StompCommand.CONNECT.equals(accessor.getCommand())) {
            String token = JwtUtils.extractRawToken(
                    accessor.getFirstNativeHeader("Authorization"),
                    accessor.getFirstNativeHeader("token")
            );
            if (!StringUtils.hasText(token)) {
                log.warn("WebSocket CONNECT rejected: missing JWT token");
                throw new MessageDeliveryException("WebSocket未认证：缺少有效Token");
            }
            try {
                Claims claims = JwtUtils.parseJWT(token);
                if (tokenRevocationService.isRevoked(token, claims)) {
                    throw new MessageDeliveryException("WebSocket未认证：Token已失效");
                }
                String userId = String.valueOf(claims.get("id"));
                Principal userPrincipal = () -> userId;
                accessor.setUser(userPrincipal);
                log.debug("WebSocket CONNECT authenticated for userId={}", userId);
            } catch (MessageDeliveryException ex) {
                throw ex;
            } catch (Exception e) {
                log.warn("WebSocket CONNECT rejected: invalid JWT token ({})", e.getMessage());
                throw new MessageDeliveryException("WebSocket未认证：Token无效或已过期");
            }
        }
        return message;
    }
}
