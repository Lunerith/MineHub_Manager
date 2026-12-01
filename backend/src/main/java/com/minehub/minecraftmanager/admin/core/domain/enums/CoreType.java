package com.minehub.minecraftmanager.admin.core.domain.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.minehub.minecraftmanager.admin.common.domain.exception.BusinessException;
import com.minehub.minecraftmanager.admin.common.infrastructure.results.ResultCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;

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
    private final int code;             // 核心类型编码
    private final String description;   // 核心类型描述

    /**
     * 根据编码查找服务端核心类型
     *
     * @param code 核心类型编码
     */
    public static CoreType findCode(Integer code) {
        if (code == null) throw new BusinessException(ResultCode.BAD_REQUEST, "核心类型无效");
        return Arrays.stream(values())
            .filter(coreType -> coreType.code == code).findFirst()
            .orElseThrow(() -> new BusinessException(ResultCode.BAD_REQUEST, "核心类型无效"));
    }

}
