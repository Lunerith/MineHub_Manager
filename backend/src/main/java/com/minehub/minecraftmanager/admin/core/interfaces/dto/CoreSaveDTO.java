package com.minehub.minecraftmanager.admin.core.interfaces.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 接收用户填写的核心信息
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Data
public class CoreSaveDTO {

    // 核心名称
    @NotBlank(message = "核心名称不能为空")
    @Size(max = 100, message = "核心名称长度不能超过 100 个字符")
    private String name;

    // 核心类型编码
    @NotNull(message = "核心类型不能为空")
    @Min(value = 0, message = "核心类型编码无效")
    @Max(value = 1, message = "核心类型编码无效")
    private Integer coreType;

    // 游戏版本
    @NotBlank(message = "游戏版本不能为空")
    @Size(max = 32, message = "游戏版本长度不能超过 32 个字符")
    private String gameVersion;

    // 核心备注
    @Size(max = 500, message = "核心备注长度不能超过 500 个字符")
    private String description;
}
