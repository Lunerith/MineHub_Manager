package com.minehub.minecraftmanager.admin.interfaces.websocket;

import com.minehub.minecraftmanager.admin.application.keeper.KeeperAuthenticationService.AuthenticatedKeeper;
import com.minehub.minecraftmanager.admin.application.keeper.KeeperCredentialInvalidated;
import com.minehub.minecraftmanager.admin.domain.keeper.repository.KeeperRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.WebSocketSession;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * 管理已认证的 Keeper 连接
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Slf4j
@Component
@RequiredArgsConstructor
public class KeeperSessions {

    private final KeeperRepository repository;
    private final Map<Long, Connection> connections = new HashMap<>();

    /**
     * 注册有效连接并替换同一 Keeper 的旧连接
     *
     * @param identity 已认证的 Keeper 身份
     * @param session  WebSocket 会话
     */
    public synchronized boolean register(AuthenticatedKeeper identity, WebSocketSession session) {
        boolean valid = repository.findByCredentialId(identity.credentialId())
            .map(keeper -> keeper.getId().equals(identity.keeperId())).orElse(false);
        if (!valid) return false;
        Connection old = connections.put(identity.keeperId(), new Connection(identity.credentialId(), session));
        if (old != null && old.session() != session) close(old.session());
        return true;
    }

    /**
     * 移除已关闭的当前连接
     *
     * @param identity 已认证的 Keeper 身份
     * @param session  已关闭的 WebSocket 会话
     */
    public synchronized void remove(AuthenticatedKeeper identity, WebSocketSession session) {
        Connection current = connections.get(identity.keeperId());
        if (current != null && current.session() == session) connections.remove(identity.keeperId());
    }

    /**
     * 在凭证变更提交后关闭使用旧凭证的连接
     *
     * @param event 已失效的凭证
     */
    @TransactionalEventListener
    public synchronized void invalidate(KeeperCredentialInvalidated event) {
        Connection current = connections.get(event.keeperId());
        if (current != null && current.credentialId().equals(event.credentialId())) {
            connections.remove(event.keeperId());
            close(current.session());
        }
    }

    /**
     * 关闭不再有效的连接
     *
     * @param session WebSocket 会话
     */
    private void close(WebSocketSession session) {
        try {
            if (session.isOpen()) session.close(CloseStatus.POLICY_VIOLATION);
        } catch (IOException e) {
            log.warn("关闭 Keeper WebSocket 连接失败", e);
        }
    }

    /**
     * 当前连接和对应的凭证标识
     *
     * @param credentialId 凭证标识
     * @param session      WebSocket 会话
     */
    private record Connection(String credentialId, WebSocketSession session) {
    }
}
