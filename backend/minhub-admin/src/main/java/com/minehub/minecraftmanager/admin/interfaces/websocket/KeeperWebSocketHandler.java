package com.minehub.minecraftmanager.admin.interfaces.websocket;

import lombok.extern.slf4j.Slf4j;
import lombok.RequiredArgsConstructor;
import com.minehub.minecraftmanager.admin.application.keeper.KeeperAuthenticationService.AuthenticatedKeeper;
import com.minehub.minecraftmanager.common.interfaces.websocket.WebSocketMessage;
import com.minehub.minecraftmanager.common.interfaces.websocket.WebSocketTypeEnum;
import org.jspecify.annotations.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.handler.AbstractWebSocketHandler;
import org.springframework.web.socket.adapter.NativeWebSocketSession;
import java.io.IOException;
import java.util.UUID;
import tools.jackson.databind.json.JsonMapper;

/**
 * 处理 Keeper 的 WebSocket 连接
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Slf4j
@Component
@RequiredArgsConstructor
public class KeeperWebSocketHandler extends AbstractWebSocketHandler {

    private final KeeperSessions sessions;
    private final JsonMapper jsonMapper;

    /**
     * 记录 Keeper 连接建立
     *
     * @param session WebSocket 会话
     */
    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws IOException {
        Object value = session.getAttributes().get(KeeperHandshakeInterceptor.IDENTITY);
        String requestId = UUID.randomUUID().toString();
        if (!(value instanceof AuthenticatedKeeper identity) || !sessions.register(identity, session, requestId)) {
            session.close(CloseStatus.POLICY_VIOLATION);
            return;
        }
        if (session instanceof NativeWebSocketSession nativeSession) {
            jakarta.websocket.Session socket = nativeSession.getNativeSession(jakarta.websocket.Session.class);
            if (socket != null) socket.setMaxIdleTimeout(65000);
        }
        log.info("Keeper WebSocket 连接已建立, Keeper: {}", identity.keeperId());
        session.sendMessage(new TextMessage(jsonMapper.writeValueAsString(
            WebSocketMessage.request(requestId, "keeper", "status", null))));
    }

    /**
     * 处理 Keeper 的状态响应
     *
     * @param session WebSocket 会话
     * @param message 接收到的文本消息
     */
    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws IOException {
        if (message.getPayloadLength() > 65536) {
            session.close(CloseStatus.TOO_BIG_TO_PROCESS);
            return;
        }
        try {
            WebSocketMessage<?> envelope = jsonMapper.readValue(message.getPayload(), WebSocketMessage.class);
            Object value = session.getAttributes().get(KeeperHandshakeInterceptor.IDENTITY);
            if (value instanceof AuthenticatedKeeper identity
                && envelope.type() == WebSocketTypeEnum.RESPONSE && "keeper".equals(envelope.module())
                && "status".equals(envelope.action()) && sessions.confirmStatus(identity, session, envelope.requestId())) {
                log.info("已收到 Keeper 状态响应, Keeper: {}", identity.keeperId());
            }
        } catch (RuntimeException e) {
            session.close(CloseStatus.BAD_DATA);
        }
    }

    /**
     * 记录 Keeper 连接关闭
     *
     * @param session WebSocket 会话
     * @param status 连接关闭状态
     */
    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        Object value = session.getAttributes().get(KeeperHandshakeInterceptor.IDENTITY);
        if (value instanceof AuthenticatedKeeper identity) {
            sessions.remove(identity, session);
            log.info("Keeper WebSocket 连接已关闭, Keeper: {}, 状态: {}", identity.keeperId(), status.getCode());
        }
    }

    /**
     * 记录连接传输异常
     *
     * @param session WebSocket 会话
     * @param exception 传输异常
     */
    @Override
    public void handleTransportError(WebSocketSession session, @NonNull Throwable exception) {
        log.warn("Keeper WebSocket 传输异常, 会话: {}", session.getId(), exception);
        Object value = session.getAttributes().get(KeeperHandshakeInterceptor.IDENTITY);
        if (value instanceof AuthenticatedKeeper identity) sessions.remove(identity, session);
        try {
            if (session.isOpen()) session.close(CloseStatus.SERVER_ERROR);
        } catch (IOException e) {
            log.warn("关闭异常 WebSocket 连接失败", e);
        }
    }
}
