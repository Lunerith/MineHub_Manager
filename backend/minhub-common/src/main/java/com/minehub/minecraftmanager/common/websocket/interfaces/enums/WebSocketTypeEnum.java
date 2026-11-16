package com.minehub.minecraftmanager.common.websocket.interfaces.enums;

/**
 * WebSocket 消息类型
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

public enum WebSocketTypeEnum {
    REQUEST,    // 请求消息
    RESPONSE,   // 响应消息
    EVENT       // 主动上报的事件消息
}
