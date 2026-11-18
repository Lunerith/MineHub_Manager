package com.minehub.minecraftmanager.keeper.common.application.handler;

import com.minehub.minecraftmanager.common.websocket.WebSocketMessage;

/**
 * 定义 Keeper 业务模块的消息处理接口
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

public interface ModuleMessageHandler {

    /** 获取处理器负责的模块名称 */
    String module();

    /**
     * 处理模块消息
     *
     * @param message WebSocket 消息
     */
    void handle(WebSocketMessage<?> message);
}
