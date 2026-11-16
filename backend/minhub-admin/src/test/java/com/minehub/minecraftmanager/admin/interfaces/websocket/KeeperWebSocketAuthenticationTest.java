package com.minehub.minecraftmanager.admin.interfaces.websocket;

import com.minehub.minecraftmanager.admin.application.keeper.KeeperAuthenticationService;
import com.minehub.minecraftmanager.admin.application.keeper.KeeperAuthenticationService.AuthenticatedKeeper;
import com.minehub.minecraftmanager.admin.application.keeper.KeeperService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.transaction.support.TransactionTemplate;
import java.util.HashMap;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * 验证 Keeper 握手认证和凭证失效
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@SpringBootTest
class KeeperWebSocketAuthenticationTest {

    @Autowired
    private KeeperService keeperService;

    @Autowired
    private KeeperAuthenticationService authenticationService;

    @Autowired
    private KeeperHandshakeInterceptor interceptor;

    @Autowired
    private KeeperSessions sessions;

    @Autowired
    private TransactionTemplate transactions;

    /** 验证握手拒绝无效凭证并绑定有效身份 */
    @Test
    void verifiesHandshakeCredentials() {
        var issued = keeperService.create("握手测试");
        ServerHttpRequest request = mock(ServerHttpRequest.class);
        ServerHttpResponse response = mock(ServerHttpResponse.class);
        WebSocketHandler handler = mock(WebSocketHandler.class);
        HttpHeaders headers = new HttpHeaders();
        when(request.getHeaders()).thenReturn(headers);
        Map<String, Object> attributes = new HashMap<>();

        assertFalse(interceptor.beforeHandshake(request, response, handler, attributes));
        verify(response).setStatusCode(HttpStatus.UNAUTHORIZED);
        headers.setBearerAuth(issued.key() + "x");
        assertFalse(interceptor.beforeHandshake(request, response, handler, attributes));
        headers.add(HttpHeaders.AUTHORIZATION, "Bearer " + issued.key());
        assertFalse(interceptor.beforeHandshake(request, response, handler, attributes));
        headers.setBearerAuth(issued.key());
        assertTrue(interceptor.beforeHandshake(request, response, handler, attributes));
        AuthenticatedKeeper identity = (AuthenticatedKeeper) attributes.get(KeeperHandshakeInterceptor.IDENTITY);
        assertEquals(issued.keeper().getId(), identity.keeperId());
        assertFalse(attributes.containsValue(issued.key()));
    }

    /** 验证替换连接和凭证变更时只关闭相应会话 */
    @Test
    void closesSupersededAndInvalidatedSessions() throws Exception {
        var issued = keeperService.create("连接测试");
        AuthenticatedKeeper oldIdentity = authenticationService.authenticate(issued.key()).orElseThrow();
        WebSocketSession first = mock(WebSocketSession.class);
        WebSocketSession second = mock(WebSocketSession.class);
        when(first.isOpen()).thenReturn(true);
        when(second.isOpen()).thenReturn(true);
        assertTrue(sessions.register(oldIdentity, first));
        assertTrue(sessions.register(oldIdentity, second));
        verify(first).close(CloseStatus.POLICY_VIOLATION);
        sessions.remove(oldIdentity, first);

        var rotated = keeperService.rotate(issued.keeper().getId());
        verify(second).close(CloseStatus.POLICY_VIOLATION);
        assertTrue(authenticationService.authenticate(issued.key()).isEmpty());
        assertFalse(sessions.register(oldIdentity, mock(WebSocketSession.class)));

        AuthenticatedKeeper newIdentity = authenticationService.authenticate(rotated.key()).orElseThrow();
        WebSocketSession current = mock(WebSocketSession.class);
        when(current.isOpen()).thenReturn(true);
        assertTrue(sessions.register(newIdentity, current));
        keeperService.revoke(issued.keeper().getId());
        verify(current).close(CloseStatus.POLICY_VIOLATION);
        assertTrue(authenticationService.authenticate(rotated.key()).isEmpty());
        assertFalse(sessions.register(newIdentity, mock(WebSocketSession.class)));
    }

    /** 验证事务回滚不会关闭原有连接 */
    @Test
    void rollbackKeepsExistingSession() throws Exception {
        var issued = keeperService.create("回滚测试");
        AuthenticatedKeeper identity = authenticationService.authenticate(issued.key()).orElseThrow();
        WebSocketSession session = mock(WebSocketSession.class);
        when(session.isOpen()).thenReturn(true);
        assertTrue(sessions.register(identity, session));

        transactions.executeWithoutResult(status -> {
            keeperService.revoke(issued.keeper().getId());
            status.setRollbackOnly();
        });
        verify(session, never()).close(any(CloseStatus.class));
        assertTrue(authenticationService.authenticate(issued.key()).isPresent());
        sessions.remove(identity, session);
    }
}
