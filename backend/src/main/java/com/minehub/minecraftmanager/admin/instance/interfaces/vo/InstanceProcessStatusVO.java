package com.minehub.minecraftmanager.admin.instance.interfaces.vo;

import com.minehub.minecraftmanager.admin.instance.domain.enums.InstanceStatus;
import lombok.Builder;

/**
 * 实例进程状态数据
 *
 * @param instanceId       实例 ID
 * @param status           实例进程状态
 * @param stopTimedOut     等待进程退出是否超时
 * @param recoveryRequired 是否需要人工确认遗留运行状态
 * @param message          可选的状态说明
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Builder
public record InstanceProcessStatusVO(
    String instanceId,
    InstanceStatus status,
    boolean stopTimedOut,
    boolean recoveryRequired,
    String message
) {}
