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

    STARTING("STARTING", "启动中"),
    STARTED("STARTED", "已运行"),
    STOPPING("STOPPING", "停止中"),
    STOPPED("STOPPED", "未运行"),
    DELETING("DELETING", "删除中"),
    ERROR("ERROR", "已宕机");

    @EnumValue
    private final String code;          // 状态码
    private final String description;   // 描述
}
