package com.minehub.minecraftmanager.admin.common.infrastructure.config;

import com.minehub.minecraftmanager.admin.common.infrastructure.constants.MineHubWebSocketConstants;
import com.minehub.minecraftmanager.admin.common.infrastructure.properties.WebSocketProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

/**
 * 配置 STOMP WebSocket 消息代理
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Configuration
@RequiredArgsConstructor
@EnableWebSocketMessageBroker
@EnableConfigurationProperties(WebSocketProperties.class)
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    private final WebSocketProperties properties;

    /**
     * 注册浏览器和服务端使用的 WebSocket 端点
     *
     * @param registry STOMP 端点注册器
     */
    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint(MineHubWebSocketConstants.WEBSOCKET_WEB_ENDPOINT);
    }

    /**
     * 配置应用消息和订阅消息的路由前缀
     *
     * @param registry 消息代理注册器
     */
    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {
        registry.setApplicationDestinationPrefixes(MineHubWebSocketConstants.WEBSOCKET_APPLICATION_PREFIX);
        registry.enableSimpleBroker(MineHubWebSocketConstants.WEBSOCKET_TOPIC_PREFIX, MineHubWebSocketConstants.WEBSOCKET_QUEUE_PREFIX)
                .setHeartbeatValue(new long[]{properties.heartbeatSend(), properties.heartbeatReceive()})
                .setTaskScheduler(stompHeartbeatTaskScheduler());
    }

    /**
     * 创建 STOMP 心跳任务调度器
     */
    @Bean(name = "stompHeartbeatTaskScheduler")
    public ThreadPoolTaskScheduler stompHeartbeatTaskScheduler() {
        ThreadPoolTaskScheduler scheduler = new ThreadPoolTaskScheduler();
        scheduler.setPoolSize(1);
        scheduler.setThreadNamePrefix(MineHubWebSocketConstants.STOMP_HEARTBEAT_THREAD_PREFIX);
        return scheduler;
    }
}
