package com.minehub.minecraftmanager.admin.common.domain.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.minehub.minecraftmanager.admin.common.domain.exception.BusinessException;
import lombok.Getter;
import lombok.RequiredArgsConstructor;


/**
 * 定义通用启用状态
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Getter
@RequiredArgsConstructor
public enum EnableStatus {

    DISABLED("DISABLED", "关闭"),
    ENABLED("ENABLED", "启用");

    @EnumValue
    private final String code;          // 启用状态编码
    private final String description;   // 状态描述

    /**
     * 根据编码查找启用状态
     *
     * @param code 启用状态编码
     * @return 启用状态
     */
    public static EnableStatus findByCode(String code) {
        for (EnableStatus status : values()) if (status.code.equals(code)) return status;
        throw new BusinessException(ResultCode.BAD_REQUEST, "不支持的启用状态");
    }
}
