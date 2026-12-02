package com.minehub.minecraftmanager.admin.java.interfaces.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 接收 Java 环境可用性测试请求
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Data
public class JavaEnvironmentTestDTO {

    // Java 可执行文件绝对路径
    @NotBlank(message = "Java 可执行文件路径不能为空")
    @Size(max = 1024, message = "Java 可执行文件路径长度不能超过 1024 个字符")
    private String executablePath;
}
