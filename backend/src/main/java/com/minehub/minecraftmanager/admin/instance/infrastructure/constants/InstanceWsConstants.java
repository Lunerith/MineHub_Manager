package com.minehub.minecraftmanager.admin.instance.infrastructure.constants;

import lombok.experimental.UtilityClass;

/**
 * 定义实例模块的 WebSocket 目标路径
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@UtilityClass
public class InstanceWsConstants {

    // 实例运行状态主题路径
    public final String INSTANCE_STATUS_DESTINATION = "/topic/instances/status";

    // 实例日志主题路径模板, 使用实例 ID 格式化
    public final String INSTANCE_LOG_DESTINATION_TEMPLATE = "/topic/instances/%s/logs";
}
