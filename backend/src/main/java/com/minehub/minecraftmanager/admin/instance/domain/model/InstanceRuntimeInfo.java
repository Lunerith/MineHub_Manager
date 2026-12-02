package com.minehub.minecraftmanager.admin.instance.domain.model;

import com.minehub.minecraftmanager.admin.instance.domain.enums.InstanceRunStatus;
import lombok.Builder;

/**
 * 表示实例运行信息
 *
 * @param status       实例运行状态
 * @param exitCode     进程退出码
 * @param errorMessage 错误信息
 * @param stopTimedOut 是否关服超时
 * @param epoch        后端启动标识
 * @param version      实例运行信息版本
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Builder
public record InstanceRuntimeInfo(
    InstanceRunStatus status,
    Integer exitCode,
    String errorMessage,
    boolean stopTimedOut,
    String epoch,
    String version
) {}
