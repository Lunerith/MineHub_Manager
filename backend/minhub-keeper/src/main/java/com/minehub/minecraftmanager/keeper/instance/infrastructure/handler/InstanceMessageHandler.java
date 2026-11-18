package com.minehub.minecraftmanager.keeper.instance.infrastructure.handler;

import com.minehub.minecraftmanager.common.websocket.WebSocketMessage;
import com.minehub.minecraftmanager.common.websocket.WebSocketTypeEnum;
import com.minehub.minecraftmanager.keeper.common.application.handler.ModuleMessageHandler;
import com.minehub.minecraftmanager.keeper.instance.application.InstanceProcessService;
import com.minehub.minecraftmanager.keeper.instance.infrastructure.adapter.InstanceRequestAdapter;
import com.minehub.minecraftmanager.keeper.instance.infrastructure.dto.InstanceRequestDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * 处理 Admin 发送的实例消息
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Slf4j
@Component
@RequiredArgsConstructor
public class InstanceMessageHandler implements ModuleMessageHandler {

    private final ObjectMapper objectMapper;
    private final InstanceRequestAdapter adapter;
    private final InstanceProcessService processService;

    /** 获取处理器负责的模块名称 */
    @Override
    public String module() { return "instance"; }

    /**
     * 根据操作类型处理实例消息
     *
     * @param message WebSocket 消息
     */
    @Override
    public void handle(WebSocketMessage<?> message) {
        if (message.version() != WebSocketMessage.CURRENT_VERSION || message.type() != WebSocketTypeEnum.REQUEST) {
            log.warn("忽略无效的实例请求, version: {}, type: {}", message.version(), message.type());
            return;
        }

        String action = message.action();
        if (action == null || action.isBlank()) {
            log.warn("收到缺少操作类型的实例消息");
            return;
        }
        switch (action) {
            case "start" -> {
                InstanceRequestDTO request = objectMapper.convertValue(message.payload(), InstanceRequestDTO.class);
                String instanceId = requireInstanceId(request == null ? null : request.instanceId());
                logResult(message, instanceId, processService.start(instanceId, () -> adapter.convert(request)));
            }
            case "stop", "restart" -> {
                String instanceId = requireInstanceId(switch (message.payload()) {
                    case InstanceRequestDTO request -> request.instanceId();
                    case Map<?, ?> payload when payload.get("instanceId") instanceof String id -> id;
                    case null, default -> null;
                });
                var result = "stop".equals(action) ? processService.stop(instanceId) : processService.restart(instanceId);
                logResult(message, instanceId, result);
            }
            default -> log.warn("未知实例操作: {}", action);
        }
    }

    /**
     * 校验请求指定了实例
     *
     * @param instanceId 实例 ID
     * @return 已校验的实例 ID
     */
    private String requireInstanceId(String instanceId) {
        if (instanceId == null || instanceId.isBlank()) {
            throw new IllegalArgumentException("实例请求缺少实例 ID");
        }
        return instanceId;
    }

    /**
     * 记录实例操作的异步结果
     *
     * @param message 实例请求
     * @param instanceId 实例 ID
     * @param result 实例操作结果
     */
    private void logResult(WebSocketMessage<?> message, String instanceId, CompletableFuture<Void> result) {
        result.whenComplete((ignored, error) -> {
            if (error == null) {
                log.info("实例操作完成, instanceId: {}, action: {}, requestId: {}", instanceId, message.action(), message.requestId());
            } else {
                log.warn("实例操作未完成, instanceId: {}, action: {}, requestId: {}", instanceId, message.action(), message.requestId(), error);
            }
        });
    }
}
