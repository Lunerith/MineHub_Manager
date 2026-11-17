package com.minehub.minecraftmanager.keeper.common.application.service;

import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.stomp.StompHeaders;
import org.springframework.messaging.simp.stomp.StompSession;
import org.springframework.messaging.simp.stomp.StompSessionHandlerAdapter;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.client.standard.StandardWebSocketClient;
import org.springframework.web.socket.messaging.WebSocketStompClient;

/**
 * 连接 Admin 的 STOMP 服务
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Slf4j
@Component
public class AdminWebSocketService {

    private final String adminUrl;
    private final WebSocketStompClient stompClient;

    /**
     * 创建 Admin WebSocket 客户端
     *
     * @param adminUrl Admin WebSocket 地址
     */
    public AdminWebSocketService(@Value("${minehub.admin.websocket-url}") String adminUrl) {
        this.adminUrl = adminUrl;
        this.stompClient = new WebSocketStompClient(new StandardWebSocketClient());
    }

    /** 应用层启动后连接 Admin */
    @EventListener(ApplicationReadyEvent.class)
    public void connect() {
        stompClient.connectAsync(adminUrl, new StompSessionHandlerAdapter() {

            @Override
            public void afterConnected(@NonNull StompSession session, @NonNull StompHeaders headers) {
                log.info("已连接 Admin WebSocket");
            }
        }).whenComplete((session, error) -> {
            if (error != null) log.error("连接 Admin WebSocket 失败", error);
        });
    }
}
