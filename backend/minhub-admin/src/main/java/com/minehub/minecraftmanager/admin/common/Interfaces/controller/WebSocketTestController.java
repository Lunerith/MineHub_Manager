package com.minehub.minecraftmanager.admin.common.Interfaces.controller;

import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Controller;

/**
 * 处理 WebSocket 连通性消息
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Controller
public class WebSocketTestController {

    /**
     * 回复连通性消息
     *
     * @param message 客户端发送的消息
     */
    @MessageMapping("/ping")
    @SendTo("/topic/pong")
    public String ping(String message) {
        return "收到: " + message;
    }
}
