package com.minehub.minecraftmanager.admin.common.infrastructure.config;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.messaging.simp.broker.SimpleBrokerMessageHandler;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;

/**
 * 验证 WebSocket 消息代理的心跳配置
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@SpringBootTest(properties = {"minehub.websocket.heartbeat-send=15000", "minehub.websocket.heartbeat-receive=20000"})
class WebSocketConfigTest {

    @Autowired
    private SimpleBrokerMessageHandler broker;

    /** 自定义心跳间隔应用到消息代理 */
    @Test
    void usesConfiguredHeartbeat() {
        assertArrayEquals(new long[]{15_000, 20_000}, broker.getHeartbeatValue());
    }
}
