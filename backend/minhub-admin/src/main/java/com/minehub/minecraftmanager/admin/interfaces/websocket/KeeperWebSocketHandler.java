package com.minehub.minecraftmanager.admin.interfaces.websocket;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.AbstractWebSocketHandler;

/**
 * 处理 Keeper 的 WebSocket 连接
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Slf4j
@Component
public class KeeperWebSocketHandler extends AbstractWebSocketHandler {

    /**
     * 记录 Keeper 连接建立
     *
     * @param session WebSocket 会话
     */
    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        log.info("Keeper WebSocket 连接已建立, 会话: {}", session.getId());
    }

    /**
     * 记录 Keeper 连接关闭
     *
     * @param session WebSocket 会话
     * @param status 连接关闭状态
     */
    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        log.info("Keeper WebSocket 连接已关闭, 会话: {}, 状态: {}", session.getId(), status.getCode());
    }

    /**
     * 记录连接传输异常
     *
     * @param session WebSocket 会话
     * @param exception 传输异常
     */
    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) {
        log.warn("Keeper WebSocket 传输异常, 会话: {}", session.getId(), exception);
    }
}
