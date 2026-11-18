package com.minehub.minecraftmanager.keeper.instance.infrastructure.dto;

import java.util.List;

/**
 * Admin 发送的实例请求, 启动时需提供完整配置
 *
 * @param instanceId 实例 ID
 * @param javaPath 可选的 Java 路径, 提供时必须与 Keeper 配置一致
 * @param jvmArguments Keeper 允许的垃圾回收器参数
 * @param workingDirectory 实例工作目录
 * @param minMemoryMb 初始内存, 单位为 MB
 * @param maxMemoryMb 最大内存, 单位为 MB
 * @param serverJar 服务端核心文件名称
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

public record InstanceRequestDTO(
    String instanceId,
    String javaPath,
    List<String> jvmArguments,
    String workingDirectory,
    long minMemoryMb,
    long maxMemoryMb,
    String serverJar
) {}
