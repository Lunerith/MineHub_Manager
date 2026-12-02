package com.minehub.minecraftmanager.admin.instance.interfaces.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

/**
 * 接收单例服创建请求及所选核心
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Getter
@Setter
public class InstanceCreateDTO extends InstanceSaveDTO {

    // 来源核心 ID
    @NotBlank(message = "请选择核心")
    @Pattern(regexp = "[1-9][0-9]{0,18}", message = "核心 ID 无效")
    @DecimalMax(value = "9223372036854775807", message = "核心 ID 无效")
    private String coreId;

    // Java 环境 ID
    @NotBlank(message = "请选择 Java 环境")
    @Pattern(regexp = "[1-9][0-9]{0,18}", message = "Java 环境 ID 无效")
    @DecimalMax(value = "9223372036854775807", message = "Java 环境 ID 无效")
    private String javaEnvironmentId;
}
