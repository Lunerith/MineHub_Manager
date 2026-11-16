package com.minehub.minecraftmanager.admin.interfaces.websocket;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

/**
 * 配置 Keeper WebSocket 端点
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Configuration
@EnableWebSocket
public class KeeperWebSocketConfig implements WebSocketConfigurer {

    private final KeeperWebSocketHandler handler;
    private final KeeperHandshakeInterceptor interceptor;

    /**
     * 注入 Keeper WebSocket 处理器
     *
     * @param handler Keeper 连接处理器
     * @param interceptor Keeper 握手认证拦截器
     */
    public KeeperWebSocketConfig(KeeperWebSocketHandler handler, KeeperHandshakeInterceptor interceptor) {
        this.handler = handler;
        this.interceptor = interceptor;
    }

    /**
     * 注册 Keeper WebSocket 端点
     *
     * @param registry WebSocket 处理器注册表
     */
    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(handler, "/ws/keeper").addInterceptors(interceptor);
    }
}
