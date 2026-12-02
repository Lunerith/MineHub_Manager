package com.minehub.minecraftmanager.admin.instance.interfaces.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

/**
 * 表示实例命令请求
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Data
public class InstanceCommandDTO {

    // 单行命令
    @NotBlank(message = "命令不能为空")
    @Pattern(regexp = "[^\\r\\n]*", message = "命令必须为单行")
    private String command;
}
