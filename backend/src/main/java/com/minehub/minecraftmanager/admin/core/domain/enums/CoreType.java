package com.minehub.minecraftmanager.admin.core.domain.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.minehub.minecraftmanager.admin.common.domain.enums.ResultCode;
import com.minehub.minecraftmanager.admin.common.domain.exception.BusinessException;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 定义核心类型
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Getter
@RequiredArgsConstructor
public enum CoreType {

    PURPUR(0, "Purpur"),
    PAPER(1, "Paper");

    @EnumValue
    private final int code;             // 启用状态编码
    private final String description;   // 状态描述

    /**
     * 根据类型编码查找类型
     *
     * @param code  类型编码
     * @return      核心类型
     */
    public static CoreType findByCode(int code) {
        for (CoreType type : values()) if (type.code == code) return type;
        throw new BusinessException(ResultCode.BAD_REQUEST, "不支持的核心类型");
    }
}
