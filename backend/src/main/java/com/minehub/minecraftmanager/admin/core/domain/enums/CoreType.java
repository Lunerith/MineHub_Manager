package com.minehub.minecraftmanager.admin.core.domain.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;
import java.util.Optional;

/**
 * 定义 Minecraft 服务端核心类型
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Getter
@RequiredArgsConstructor
public enum CoreType {

    PAPER(0, "Paper"),
    PURPUR(1, "Purpur");

    @EnumValue
    private final int code;              // 核心类型编码
    private final String description;   // 核心类型描述

    /** 根据编码查找服务端核心类型 */
    public static Optional<CoreType> fromCode(int code) {
        return Arrays.stream(values()).filter(coreType -> coreType.code == code).findFirst();
    }

}
