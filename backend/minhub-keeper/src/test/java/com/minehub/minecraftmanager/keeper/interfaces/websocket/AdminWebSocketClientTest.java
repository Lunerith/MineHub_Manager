package com.minehub.minecraftmanager.keeper.interfaces.websocket;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.test.util.ReflectionTestUtils;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpResponse;
import java.net.http.WebSocket;
import java.net.http.WebSocketHandshakeException;
import java.nio.ByteBuffer;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import tools.jackson.databind.json.JsonMapper;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 验证 Keeper WebSocket 消息和连接生命周期
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

class AdminWebSocketClientTest {

    /** 验证分片请求会产生使用共同信封的响应 */
    @Test
    void respondsToFragmentedStatusRequest() {
        HttpClient http = mock(HttpClient.class);
        ScheduledExecutorService scheduler = mock(ScheduledExecutorService.class);
        WebSocket socket = mock(WebSocket.class);
        when(socket.sendText(anyString(), eq(true))).thenReturn(CompletableFuture.completedFuture(socket));
        AdminWebSocketClient client = new AdminWebSocketClient(URI.create("ws://localhost/ws/keeper"),
            "key", JsonMapper.builder().build(), http, scheduler);
        client.onOpen(socket);
        client.onText(socket, "{\"requestId\":\"1\",\"type\":\"REQUEST\",", false);
        client.onText(socket, "\"module\":\"keeper\",\"action\":\"status\",\"payload\":null,\"timestamp\":1}", true);
        ArgumentCaptor<String> sent = ArgumentCaptor.forClass(String.class);
        verify(socket).sendText(sent.capture(), eq(true));
        assertTrue(sent.getValue().contains("\"type\":\"RESPONSE\""));
        assertTrue(sent.getValue().contains("\"requestId\":\"1\""));
        verify(socket, times(3)).request(1);
        client.close();
        verify(http).shutdownNow();
    }

    /** 验证心跳发送和异常断线后的重试调度 */
    @Test
    void sendsHeartbeatAndSchedulesReconnect() {
        HttpClient http = mock(HttpClient.class);
        ScheduledExecutorService scheduler = mock(ScheduledExecutorService.class);
        WebSocket socket = mock(WebSocket.class);
        when(socket.sendPing(any(ByteBuffer.class))).thenReturn(CompletableFuture.completedFuture(socket));
        AdminWebSocketClient client = new AdminWebSocketClient(URI.create("ws://localhost/ws/keeper"),
            "key", JsonMapper.builder().build(), http, scheduler);
        client.onOpen(socket);
        ArgumentCaptor<Runnable> heartbeat = ArgumentCaptor.forClass(Runnable.class);
        verify(scheduler).scheduleAtFixedRate(heartbeat.capture(), eq(20L), eq(20L), eq(TimeUnit.SECONDS));
        heartbeat.getValue().run();
        verify(socket).sendPing(any(ByteBuffer.class));
        client.onClose(socket, 1006, "");
        verify(scheduler).schedule(any(Runnable.class), eq(1L), eq(TimeUnit.SECONDS));
        client.close();
    }

    /** 验证心跳超时后中断旧连接并安排重试 */
    @Test
    void reconnectsAfterHeartbeatTimeout() {
        ScheduledExecutorService scheduler = mock(ScheduledExecutorService.class);
        WebSocket socket = mock(WebSocket.class);
        AdminWebSocketClient client = new AdminWebSocketClient(URI.create("ws://localhost/ws/keeper"),
            "key", JsonMapper.builder().build(), mock(HttpClient.class), scheduler);
        client.onOpen(socket);
        ArgumentCaptor<Runnable> heartbeat = ArgumentCaptor.forClass(Runnable.class);
        verify(scheduler).scheduleAtFixedRate(heartbeat.capture(), eq(20L), eq(20L), eq(TimeUnit.SECONDS));
        ReflectionTestUtils.setField(client, "lastPong", System.nanoTime() - TimeUnit.SECONDS.toNanos(61));
        heartbeat.getValue().run();
        verify(socket).abort();
        verify(scheduler).schedule(any(Runnable.class), eq(1L), eq(TimeUnit.SECONDS));
        client.close();
    }

    /** 验证策略关闭后不会重试旧密钥 */
    @Test
    void doesNotRetryPolicyClose() {
        ScheduledExecutorService scheduler = mock(ScheduledExecutorService.class);
        WebSocket socket = mock(WebSocket.class);
        AdminWebSocketClient client = new AdminWebSocketClient(URI.create("ws://localhost/ws/keeper"),
            "key", JsonMapper.builder().build(), mock(HttpClient.class), scheduler);
        client.onOpen(socket);
        client.onClose(socket, 1008, "");
        verify(scheduler, never()).schedule(any(Runnable.class), anyLong(), any());
        client.close();
    }

    /** 验证密钥被拒绝时不安排重试 */
    @Test
    void doesNotRetryUnauthorizedHandshake() {
        HttpClient http = mock(HttpClient.class);
        WebSocket.Builder builder = mock(WebSocket.Builder.class, RETURNS_SELF);
        HttpResponse<?> response = mock(HttpResponse.class);
        ScheduledExecutorService scheduler = mock(ScheduledExecutorService.class);
        when(response.statusCode()).thenReturn(401);
        when(http.newWebSocketBuilder()).thenReturn(builder);
        when(builder.buildAsync(any(URI.class), any(WebSocket.Listener.class)))
            .thenReturn(CompletableFuture.failedFuture(new WebSocketHandshakeException(response)));
        AdminWebSocketClient client = new AdminWebSocketClient(URI.create("ws://localhost/ws/keeper"),
            "key", JsonMapper.builder().build(), http, scheduler);
        client.connect();
        verify(builder).connectTimeout(Duration.ofSeconds(10));
        verify(scheduler, never()).schedule(any(Runnable.class), anyLong(), any());
        client.close();
    }
}
