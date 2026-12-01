package com.minehub.minecraftmanager.admin.common.infrastructure.config;

import lombok.experimental.UtilityClass;

/**
 * 定义 MineHub 项目的固定配置
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@UtilityClass
public class MineHubConfig {

    // 服务端核心文件目录
    public final String CORE_DIRECTORY = "core";

    // 服务端实例目录
    public final String INSTANCE_DIRECTORY = "instances";

    // Web 客户端的 WebSocket 连接端点
    public final String WEBSOCKET_WEB_ENDPOINT = "/ws/web";

    // 应用消息目标前缀
    public final String WEBSOCKET_APPLICATION_PREFIX = "/app";

    // 主题消息目标前缀
    public final String WEBSOCKET_TOPIC_PREFIX = "/topic";

    // 队列消息目标前缀
    public final String WEBSOCKET_QUEUE_PREFIX = "/queue";

    // STOMP 心跳调度线程名称前缀
    public final String STOMP_HEARTBEAT_THREAD_PREFIX = "stomp-heartbeat-";
}
