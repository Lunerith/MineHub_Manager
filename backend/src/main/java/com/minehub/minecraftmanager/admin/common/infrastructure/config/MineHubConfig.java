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

    public final String CORE_DIRECTORY = "core";
    public final String INSTANCE_DIRECTORY = "instances";
    public final String WEBSOCKET_WEB_ENDPOINT = "/ws/web";
    public final String WEBSOCKET_APPLICATION_PREFIX = "/app";
    public final String WEBSOCKET_TOPIC_PREFIX = "/topic";
    public final String WEBSOCKET_QUEUE_PREFIX = "/queue";
    public final String STOMP_HEARTBEAT_THREAD_PREFIX = "stomp-heartbeat-";
}
