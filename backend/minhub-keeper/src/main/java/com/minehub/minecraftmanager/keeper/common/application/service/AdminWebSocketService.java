package com.minehub.minecraftmanager.keeper.common.application.service;

import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.stomp.StompHeaders;
import org.springframework.messaging.simp.stomp.StompSession;
import org.springframework.messaging.simp.stomp.StompSessionHandlerAdapter;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.client.standard.StandardWebSocketClient;
import org.springframework.web.socket.messaging.WebSocketStompClient;

import java.time.Instant;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ScheduledFuture;

/**
 * 管理与 Admin 的 STOMP 连接
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Slf4j
@Component
public class AdminWebSocketService {

    private final String adminUrl;
    private final TaskScheduler taskScheduler;
    private final WebSocketStompClient stompClient;

    private boolean stopped;
    private boolean connecting;
    private long connectionGeneration;
    private StompSession currentSession;
    private ScheduledFuture<?> reconnectTask;
    private CompletableFuture<StompSession> connectionFuture;

    private static final long RECONNECT_DELAY_MILLIS = 5000;
    private static final long HEARTBEAT_INTERVAL_MILLIS = 10000;


    /**
     * 创建 Admin WebSocket 客户端
     *
     * @param adminUrl Admin WebSocket 地址
     * @param taskScheduler Keeper 任务调度器
     */
    public AdminWebSocketService(@Value("${minehub.admin.websocket-url}") String adminUrl, @Qualifier("keeperTaskScheduler") TaskScheduler taskScheduler) {
        this.adminUrl = adminUrl;
        this.taskScheduler = taskScheduler;
        this.stompClient = new WebSocketStompClient(new StandardWebSocketClient());
        this.stompClient.setTaskScheduler(taskScheduler);
        this.stompClient.setDefaultHeartbeat(new long[] {
            HEARTBEAT_INTERVAL_MILLIS,
            HEARTBEAT_INTERVAL_MILLIS
        });
    }

    /** 应用层启动后连接 Admin */
    @EventListener(ApplicationReadyEvent.class)
    public void connect() { startConnection(); }

    /** 开始一次连接 */
    private synchronized void startConnection() {
        if (stopped || connecting || currentSession != null) return;
        connecting = true;
        long generation = ++connectionGeneration;
        try {
            connectionFuture = stompClient.connectAsync(
                adminUrl,
                new AdminSessionHandler(generation)
            );
            connectionFuture.whenComplete((session, error) -> {
                if (error != null) {
                    handleConnectionFailure(generation, error);
                }
            });
        } catch (RuntimeException error) { handleConnectionFailure(generation, error); }
    }

    /**
     * 处理连接失败并安排重连
     *
     * @param generation 当前连接代次
     * @param error 连接错误
     */
    private synchronized void handleConnectionFailure(long generation, Throwable error) {
        if (stopped || generation != connectionGeneration) return;
        connecting = false;
        connectionFuture = null;
        currentSession = null;
        connectionGeneration++;
        log.warn("Admin WebSocket 连接失败, {} 毫秒后重试", RECONNECT_DELAY_MILLIS, error);
        scheduleReconnect();
    }

    /** 安排下一次重连 */
    private synchronized void scheduleReconnect() {
        if (stopped || reconnectTask != null) return;
        reconnectTask = taskScheduler.schedule(() -> {
            synchronized (AdminWebSocketService.this) {
                reconnectTask = null;
                if (stopped) return;
            }
            startConnection();
        }, Instant.now().plusMillis(RECONNECT_DELAY_MILLIS));
    }

    /** 关闭连接并取消重连任务 */
    @PreDestroy
    public synchronized void close() {
        stopped = true;
        connectionGeneration++;
        if (reconnectTask != null) {
            reconnectTask.cancel(false);
            reconnectTask = null;
        }
        if (connectionFuture != null) {
            connectionFuture.cancel(true);
            connectionFuture = null;
        }
        if (currentSession != null && currentSession.isConnected()) {
            currentSession.disconnect();
        }
        currentSession = null;
        stompClient.stop();
    }

    /**
     * 处理 Admin STOMP 会话事件
     *
     * @author 超超热爱生活
     * @since 1.0.0
     */

    private class AdminSessionHandler extends StompSessionHandlerAdapter {

        private final long generation;

        /**
         * 创建会话处理器
         *
         * @param generation 当前连接代次
         */
        private AdminSessionHandler(long generation) { this.generation = generation; }

        /**
         * 处理连接成功
         *
         * @param session STOMP 会话
         * @param headers 连接响应头
         */
        @Override
        public void afterConnected(@NonNull StompSession session, @NonNull StompHeaders headers) {
            synchronized (AdminWebSocketService.this) {
                if (stopped || generation != connectionGeneration) {
                    session.disconnect();
                    return;
                }
                connecting = false;
                connectionFuture = null;
                currentSession = session;
            }
            log.info("已连接 Admin WebSocket");
            // 后续需要的 Keeper 消息订阅在这里建立
        }

        /**
         * 处理传输错误并安排重连
         *
         * @param session STOMP 会话
         * @param exception 传输错误
         */
        @Override
        public void handleTransportError(@NonNull StompSession session, @NonNull Throwable exception) {
            synchronized (AdminWebSocketService.this) {
                if (stopped || generation != connectionGeneration) return;
                connecting = false;
                connectionFuture = null;
                currentSession = null;
                connectionGeneration++;
                log.warn("Admin WebSocket 连接中断, {} 毫秒后重试", RECONNECT_DELAY_MILLIS, exception);
                scheduleReconnect();
            }
        }
    }
}
