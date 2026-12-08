package com.minehub.minecraftmanager.admin.common.domain.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.minehub.minecraftmanager.admin.common.domain.exception.BusinessException;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;

/**
 * 定义通用启用状态
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Getter
@RequiredArgsConstructor
public enum EnableStatus {

    DISABLED(0, "关闭"),
    ENABLED(1, "启用");

    @EnumValue
    private final int code;             // 启用状态编码
    private final String description;   // 状态描述

}
