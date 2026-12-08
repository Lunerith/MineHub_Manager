package com.minehub.minecraftmanager.admin.java.interfaces.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Java 环境保存请求
 *
 * @param javaName        Java 名称
 * @param javaVersion     Java 版本
 * @param javaPath        Java 可执行文件路径
 * @param javaDescription Java 描述
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

public record JavaSaveDTO(

    // Java 名称
    @NotBlank
    @Size(max = 100)
    String javaName,

    // Java 版本
    @NotBlank
    @Size(max = 100)
    String javaVersion,

    // Java 可执行文件路径
    @NotBlank
    @Size(max = 1024)
    String javaPath,

    // Java 描述
    @Size(max = 500)
    String javaDescription
) {}
