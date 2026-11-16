package com.minehub.minecraftmanager.keeper.interfaces.websocket;

import jakarta.annotation.PreDestroy;
import com.minehub.minecraftmanager.common.interfaces.websocket.WebSocketMessage;
import com.minehub.minecraftmanager.common.interfaces.websocket.WebSocketTypeEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.WebSocket;
import java.net.http.WebSocketHandshakeException;
import java.nio.ByteBuffer;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import tools.jackson.databind.json.JsonMapper;

/**
 * 管理到 Admin 的 WebSocket 连接
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Slf4j
@Component
public class AdminWebSocketClient implements WebSocket.Listener {

    private final URI url;
    private final String keeperKey;
    private final JsonMapper jsonMapper;
    private boolean stopped;
    private boolean connecting;
    private int failures;
    private WebSocket socket;
    private final HttpClient httpClient;
    private final ScheduledExecutorService scheduler;
    private ScheduledFuture<?> retryTask;
    private ScheduledFuture<?> heartbeatTask;
    private long lastPong;
    private final StringBuilder incoming = new StringBuilder();

    /**
     * 配置 Admin WebSocket 地址
     *
     * @param url Admin WebSocket 地址
     * @param keeperKey Keeper 连接密钥
     * @param jsonMapper JSON 编解码器
     */
    @Autowired
    public AdminWebSocketClient(@Value("${minehub.admin.websocket-url}") URI url,
                                @Value("${minehub.admin.keeper-key}") String keeperKey, JsonMapper jsonMapper) {
        this(url, keeperKey, jsonMapper, HttpClient.newHttpClient(), Executors.newSingleThreadScheduledExecutor());
    }

    /**
     * 配置客户端及连接资源
     *
     * @param url Admin WebSocket 地址
     * @param keeperKey Keeper 连接密钥
     * @param jsonMapper JSON 编解码器
     * @param httpClient HTTP 客户端
     * @param scheduler 连接任务调度器
     */
    AdminWebSocketClient(URI url, String keeperKey, JsonMapper jsonMapper, HttpClient httpClient,
                         ScheduledExecutorService scheduler) {
        this.url = url;
        this.keeperKey = keeperKey;
        this.jsonMapper = jsonMapper;
        this.httpClient = httpClient;
        this.scheduler = scheduler;
    }

    /** 应用启动完成后连接 Admin */
    @EventListener(ApplicationReadyEvent.class)
    public synchronized void connect() {
        if (stopped || connecting || socket != null) return;
        if (keeperKey.isBlank()) {
            log.warn("未配置 Keeper 连接密钥, 无法连接 Admin");
            return;
        }
        connecting = true;
        try {
            httpClient.newWebSocketBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .header("Authorization", "Bearer " + keeperKey)
                .buildAsync(url, this)
                .whenComplete((connection, error) -> {
                    if (error != null) connectionFailed(error);
                });
        } catch (IllegalArgumentException e) {
            connecting = false;
            log.warn("Admin WebSocket 地址或 Keeper 密钥配置无效");
        }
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
        connecting = false;
        socket = webSocket;
        failures = 0;
        lastPong = System.nanoTime();
        heartbeatTask = scheduler.scheduleAtFixedRate(this::heartbeat, 20, 20, TimeUnit.SECONDS);
        log.info("Admin WebSocket 连接已建立");
        webSocket.request(1);
    }

    /**
     * 处理 Admin 发送的消息并响应状态请求
     *
     * @param webSocket 当前连接
     * @param data 消息片段
     * @param last 是否为最后一个片段
     */
    @Override
    public synchronized CompletionStage<?> onText(WebSocket webSocket, CharSequence data, boolean last) {
        if (webSocket != socket) return CompletableFuture.completedFuture(null);
        if (incoming.length() + data.length() > 65536) {
            incoming.setLength(0);
            webSocket.sendClose(1009, "Message too large");
            webSocket.request(1);
            return CompletableFuture.completedFuture(null);
        }
        incoming.append(data);
        if (last) {
            try {
                WebSocketMessage<?> message = jsonMapper.readValue(incoming.toString(), WebSocketMessage.class);
                if (message.type() == WebSocketTypeEnum.REQUEST && "keeper".equals(message.module())
                    && "status".equals(message.action()) && message.requestId() != null) {
                    String response = jsonMapper.writeValueAsString(WebSocketMessage.response(
                        message.requestId(), "keeper", "status", Map.of("status", "running")));
                    webSocket.sendText(response, true).exceptionally(error -> {
                        onError(webSocket, error);
                        return null;
                    });
                }
            } catch (RuntimeException e) {
                log.warn("Admin WebSocket 消息格式错误");
            } finally {
                incoming.setLength(0);
            }
        }
        webSocket.request(1);
        return CompletableFuture.completedFuture(null);
    }

    /**
     * 更新心跳响应时间
     *
     * @param webSocket 当前连接
     * @param message 心跳响应内容
     */
    @Override
    public synchronized CompletionStage<?> onPong(WebSocket webSocket, ByteBuffer message) {
        if (webSocket == socket) lastPong = System.nanoTime();
        webSocket.request(1);
        return CompletableFuture.completedFuture(null);
    }

    /**
     * 记录 Admin 连接关闭
     *
     * @param webSocket     已关闭的连接
     * @param statusCode    关闭状态码
     * @param reason        关闭原因
     */
    @Override
    public synchronized CompletionStage<?> onClose(WebSocket webSocket, int statusCode, String reason) {
        log.info("Admin WebSocket 连接已关闭, 状态: {}", statusCode);
        if (webSocket == socket) {
            clearConnection();
            if (statusCode == 1008) log.warn("Admin 拒绝当前连接, 请检查密钥或重复连接");
            else scheduleRetry();
        }
        return null;
    }

    /**
     * 记录连接传输异常
     *
     * @param webSocket 发生异常的连接
     * @param error     传输异常
     */
    @Override
    public synchronized void onError(WebSocket webSocket, Throwable error) {
        log.warn("Admin WebSocket 传输异常", error);
        if (webSocket == socket) {
            clearConnection();
            webSocket.abort();
            scheduleRetry();
        }
    }

    /**
     * 处理连接失败并决定是否重试
     *
     * @param error 连接异常
     */
    private synchronized void connectionFailed(Throwable error) {
        connecting = false;
        Throwable cause = error;
        while (cause.getCause() != null) cause = cause.getCause();
        if (cause instanceof WebSocketHandshakeException handshake && handshake.getResponse().statusCode() == 401) {
            log.warn("Admin 拒绝 Keeper 密钥, 请检查配置");
            return;
        }
        log.warn("连接 Admin WebSocket 失败", error);
        scheduleRetry();
    }

    /** 为失败的连接安排退避重试 */
    private synchronized void scheduleRetry() {
        if (stopped || (retryTask != null && !retryTask.isDone())) return;
        long delay = Math.min(60, 1L << Math.min(failures++, 6));
        retryTask = scheduler.schedule(() -> {
            synchronized (this) { retryTask = null; }
            connect();
        }, delay, TimeUnit.SECONDS);
    }

    /** 发送心跳并在响应超时后重连 */
    private synchronized void heartbeat() {
        if (socket == null || stopped) return;
        if (System.nanoTime() - lastPong > TimeUnit.SECONDS.toNanos(60)) {
            WebSocket expired = socket;
            clearConnection();
            expired.abort();
            scheduleRetry();
            return;
        }
        WebSocket current = socket;
        current.sendPing(ByteBuffer.allocate(0)).exceptionally(error -> {
            onError(current, error);
            return null;
        });
    }

    /** 清理当前连接状态 */
    private void clearConnection() {
        socket = null;
        incoming.setLength(0);
        if (heartbeatTask != null) heartbeatTask.cancel(false);
        heartbeatTask = null;
    }

    /** 应用关闭时关闭连接 */
    @PreDestroy
    public synchronized void close() {
        stopped = true;
        if (retryTask != null) retryTask.cancel(false);
        if (heartbeatTask != null) heartbeatTask.cancel(false);
        if (socket != null) socket.abort();
        httpClient.shutdownNow();
        scheduler.shutdownNow();
    }
}
