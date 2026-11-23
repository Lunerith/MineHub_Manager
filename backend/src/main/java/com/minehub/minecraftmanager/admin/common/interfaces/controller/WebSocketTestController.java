package com.minehub.minecraftmanager.admin.common.interfaces.controller;

import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Controller;

/**
 * 提供 STOMP WebSocket 连通性回声处理
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Controller
public class WebSocketTestController {

    /**
     * 将客户端测试消息发送到公共回声主题
     *
     * @param message 客户端消息
     */
    @MessageMapping("/ping")
    @SendTo("/topic/pong")
    public String ping(@Payload String message) {
        return message;
    }
}
