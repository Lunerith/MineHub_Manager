package com.minehub.minecraftmanager.common.websocket.interfaces.message;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.minehub.minecraftmanager.common.websocket.interfaces.enums.WebSocketTypeEnum;

/**
 * WebSocket 消息类型信封
 *
 * @author 超超热爱生活
 * @since 1.0.0
 *
 * @param requestId     请求 ID
 * @param type          消息类型
 * @param module        业务模块
 * @param action        业务操作
 * @param payload       数据载体
 * @param timestamp     时间戳
 */

@JsonPropertyOrder({"requestId", "type", "module", "action", "payload", "timestamp"})
public record WebSocketMessage<T>(
    String requestId,
    WebSocketTypeEnum type,
    String module,
    String action,
    T payload,
    long timestamp
) {

    /**
     * 创建带当前时间戳的消息
     *
     * @param requestId 请求 ID
     * @param type      消息类型
     * @param module    业务模块
     * @param action    业务操作
     * @param payload   数据载体
     */
    private WebSocketMessage(String requestId, WebSocketTypeEnum type, String module, String action, T payload) {
        this(requestId, type, module, action, payload, System.currentTimeMillis());
    }

    /**
     * 创建请求消息
     *
     * @param requestId 请求 ID
     * @param module    业务模块
     * @param action    业务操作
     * @param payload   数据载体
     */
    public static <T> WebSocketMessage<T> request(String requestId, String module, String action, T payload) {
        return new WebSocketMessage<>(requestId, WebSocketTypeEnum.REQUEST, module, action, payload);
    }

    /**
     * 创建响应消息
     *
     * @param requestId 对应请求的 ID
     * @param module    业务模块
     * @param action    业务操作
     * @param payload   数据载体
     */
    public static <T> WebSocketMessage<T> response(String requestId, String module, String action, T payload) {
        return new WebSocketMessage<>(requestId, WebSocketTypeEnum.RESPONSE, module, action, payload);
    }

    /**
     * 创建事件消息
     *
     * @param module  业务模块
     * @param action  业务操作
     * @param payload 数据载体
     */
    public static <T> WebSocketMessage<T> event(String module, String action, T payload) {
        return new WebSocketMessage<>(null, WebSocketTypeEnum.EVENT, module, action, payload);
    }
}
