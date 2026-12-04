package com.minehub.minecraftmanager.admin.instance.interfaces.vo;

import lombok.Builder;

/**
 * 表示实例运行信息变更
 *
 * @param instanceId   实例 ID
 * @param runStatus    实例运行状态编码
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Builder
public record InstanceStatusEventVO(String instanceId, int runStatus) {}
