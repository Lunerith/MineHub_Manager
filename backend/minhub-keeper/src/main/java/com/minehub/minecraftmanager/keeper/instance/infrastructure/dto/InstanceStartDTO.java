package com.minehub.minecraftmanager.keeper.instance.infrastructure.dto;

import java.util.List;

/**
 * Keeper 启动 Minecraft 实例所需的配置
 *
 * @param javaPath Java 可执行文件路径
 * @param jvmArguments 虚拟机参数
 * @param workingDirectory 实例工作目录
 * @param minMemoryMb 初始内存, 单位为 MB
 * @param maxMemoryMb 最大内存, 单位为 MB
 * @param serverJar 服务端核心文件名称
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

public record InstanceStartDTO(String javaPath, List<String> jvmArguments, String workingDirectory, long minMemoryMb, long maxMemoryMb, String serverJar) {}
