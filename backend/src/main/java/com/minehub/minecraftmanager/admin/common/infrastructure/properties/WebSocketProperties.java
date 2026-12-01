package com.minehub.minecraftmanager.admin.common.infrastructure.properties;

import jakarta.validation.constraints.Min;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * 绑定 WebSocket 心跳配置
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Validated
@ConfigurationProperties(prefix = "minehub.websocket")
public record WebSocketProperties(@Min(0) long heartbeatSend, @Min(0) long heartbeatReceive) {}
