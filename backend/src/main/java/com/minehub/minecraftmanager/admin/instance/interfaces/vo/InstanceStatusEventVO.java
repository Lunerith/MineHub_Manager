package com.minehub.minecraftmanager.admin.instance.interfaces.vo;

import lombok.Builder;

/**
 * 表示实例运行信息变更
 *
 * @param instanceId   实例 ID
 * @param runStatus    实例运行状态编码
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
public record InstanceStatusEventVO(String instanceId, int runStatus, Integer exitCode, String errorMessage, boolean stopTimedOut, String epoch, String version) {}
