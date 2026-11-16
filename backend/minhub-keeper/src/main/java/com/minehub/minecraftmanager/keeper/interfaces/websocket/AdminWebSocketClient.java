package com.minehub.minecraftmanager.keeper.interfaces.websocket;

import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.WebSocket;
import java.util.concurrent.CompletionStage;

/**
 * 管理到 Admin 的 WebSocket 连接
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Component
public class AdminWebSocketClient implements WebSocket.Listener {

    private static final Logger log = LoggerFactory.getLogger(AdminWebSocketClient.class);

    private final URI url;

    private WebSocket socket;

    private boolean stopped;

    /**
     * 配置 Admin WebSocket 地址
     *
     * @param url Admin WebSocket 地址
     */
    public AdminWebSocketClient(@Value("${minehub.admin.websocket-url}") URI url) {
        this.url = url;
    }

    /** 应用启动完成后连接 Admin */
    @EventListener(ApplicationReadyEvent.class)
    public void connect() {
        HttpClient.newHttpClient().newWebSocketBuilder().buildAsync(url, this)
            .whenComplete((connection, error) -> {
                if (error != null) {
                    log.warn("连接 Admin WebSocket 失败", error);
                }
            });
    }

    /**
     * 记录连接并开始接收事件
     *
     * @param webSocket 已建立的连接
     */
    @Override
    public synchronized void onOpen(WebSocket webSocket) {
        if (stopped) {
            webSocket.abort();
            return;
        }
        socket = webSocket;
        log.info("Admin WebSocket 连接已建立");
        webSocket.request(1);
    }

    /**
     * 记录 Admin 连接关闭
     *
     * @param webSocket 已关闭的连接
     * @param statusCode 关闭状态码
     * @param reason 关闭原因
     */
    @Override
    public CompletionStage<?> onClose(WebSocket webSocket, int statusCode, String reason) {
        log.info("Admin WebSocket 连接已关闭, 状态: {}", statusCode);
        return null;
    }

    /**
     * 记录连接传输异常
     *
     * @param webSocket 发生异常的连接
     * @param error 传输异常
     */
    @Override
    public void onError(WebSocket webSocket, Throwable error) {
        log.warn("Admin WebSocket 传输异常", error);
    }

    /** 应用关闭时关闭连接 */
    @PreDestroy
    public synchronized void close() {
        stopped = true;
        if (socket != null) {
            socket.sendClose(WebSocket.NORMAL_CLOSURE, "Keeper shutdown");
        }
    }
}
