package com.minehub.minecraftmanager.keeper.common.infrastructure.handler;

import com.minehub.minecraftmanager.common.websocket.WebSocketMessage;
import java.lang.reflect.Type;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import com.minehub.minecraftmanager.keeper.common.application.handler.ModuleMessageHandler;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.stomp.StompFrameHandler;
import org.springframework.messaging.simp.stomp.StompHeaders;
import org.springframework.stereotype.Component;

/**
 * 接收 Admin 消息并分发给业务模块
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Slf4j
@Component
public class AdminMessageHandler implements StompFrameHandler {

    private final Map<String, ModuleMessageHandler> handlers;

    /**
     * 创建 Admin 消息处理器
     *
     * @param moduleHandlers 所有模块消息处理器
     */
    public AdminMessageHandler(List<ModuleMessageHandler> moduleHandlers) {
        this.handlers = moduleHandlers.stream().collect(Collectors.toUnmodifiableMap(
            ModuleMessageHandler::module,
            Function.identity()
        ));
    }

    /**
     * 指定接收的消息类型
     *
     * @param headers STOMP 消息头
     * @return 消息载荷类型
     */
    @Override
    public @NonNull Type getPayloadType(@NonNull StompHeaders headers) {
        return WebSocketMessage.class;
    }

    /**
     * 根据模块名称分发消息
     *
     * @param headers STOMP 消息头
     * @param payload 消息载荷
     */
    @Override
    public void handleFrame(@NonNull StompHeaders headers, Object payload) {
        if (!(payload instanceof WebSocketMessage<?> message)) {
            log.warn("收到无法识别的 Admin 消息载荷");
            return;
        }

        if (message.module() == null || message.module().isBlank()) {
            log.warn("收到缺少模块名称的 Admin 消息");
            return;
        }

        ModuleMessageHandler handler = handlers.get(message.module());
        if (handler == null) {
            log.warn("未找到消息模块处理器: {}", message.module());
            return;
        }

        try {
            handler.handle(message);
        } catch (RuntimeException error) {
            log.error("处理 Admin 消息失败, module: {}, action: {}", message.module(), message.action(), error);
        }
    }
}
