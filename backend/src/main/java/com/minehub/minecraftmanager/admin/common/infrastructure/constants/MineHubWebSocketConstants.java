package com.minehub.minecraftmanager.admin.common.infrastructure.constants;

import lombok.experimental.UtilityClass;

/**
 * 定义 MineHub 项目的固定常量
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@UtilityClass
public class MineHubWebSocketConstants {

    // 主题消息目标前缀
    public final String WEBSOCKET_TOPIC_PREFIX = "/topic";

    // 队列消息目标前缀
    public final String WEBSOCKET_QUEUE_PREFIX = "/queue";

    // Web 客户端的 WebSocket 连接端点
    public final String WEBSOCKET_WEB_ENDPOINT = "/ws/web";

    // 应用消息目标前缀
    public final String WEBSOCKET_APPLICATION_PREFIX = "/app";

    // STOMP 心跳调度线程名称前缀
    public final String STOMP_HEARTBEAT_THREAD_PREFIX = "stomp-heartbeat-";
}
