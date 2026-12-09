package com.minehub.minecraftmanager.admin.instance.domain.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 定义实例运行状态
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Getter
@RequiredArgsConstructor
public enum InstanceStatus {

    STARTING(0, "启动中"),
    STARTED(1, "已运行"),
    STOPPING(2, "停止中"),
    STOPPED(3, "未运行"),
    DELETING(4, "删除中"),
    ERROR(5, "已宕机");

    @EnumValue
    private final int code;             // 状态码
    private final String description;   // 描述
}
