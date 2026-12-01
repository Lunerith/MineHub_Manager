package com.minehub.minecraftmanager.admin.instance.domain.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 定义 Minecraft 实例类型
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Getter
@RequiredArgsConstructor
public enum InstanceType {

    SINGLE(0, "单例服"),
    GROUP(1, "群组服");

    @EnumValue
    private final int code;             // 类型编码
    private final String description;   // 类型描述

}
