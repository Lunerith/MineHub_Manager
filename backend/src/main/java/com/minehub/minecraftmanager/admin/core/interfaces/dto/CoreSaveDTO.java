package com.minehub.minecraftmanager.admin.core.interfaces.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * 核心保存请求
 *
 * @param coreName        核心名称
 * @param coreType        核心类型编码
 * @param coreGameVersion 核心支持的游戏版本
 * @param coreDescription 核心描述
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

public record CoreSaveDTO(

    // 核心名称
    @NotBlank
    @Size(max = 100)
    String coreName,

    // 核心类型
    @NotNull
    Integer coreType,

    // 核心支持的游戏版本
    @NotBlank
    @Size(max = 12)
    @Pattern(regexp = "\\d+(\\.\\d+)+", message = "游戏版本格式错误")
    String coreGameVersion,

    // 核心描述
    @Size(max = 500)
    String coreDescription
) {}
