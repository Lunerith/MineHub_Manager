package com.minehub.minecraftmanager.admin.instance.domain.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 定义 Minecraft 实例运行状态
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Getter
@RequiredArgsConstructor
public enum InstanceRunStatus {

    STOPPED(0, "已停止"),
    STARTING(1, "启动中"),
    RUNNING(2, "运行中"),
    STOPPING(3, "停止中"),
    FAILED(4, "已宕机"),
    UNKNOWN(5, "状态未知");

    @EnumValue
    private final int code;             // 运行状态编码
    private final String description;   // 状态描述

}
