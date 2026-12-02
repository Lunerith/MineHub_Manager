package com.minehub.minecraftmanager.admin.instance.interfaces.vo;

import lombok.Builder;

/**
 * 返回单例服列表项
 *
 * @param id                实例 ID
 * @param coreId            来源核心 ID
 * @param javaEnvironmentId Java 环境 ID
 * @param javaVersion       Java 版本
 * @param name              实例名称
 * @param type              实例类型编码
 * @param gameVersion       游戏版本
 * @param coreType          核心类型编码
 * @param minMemoryMb       最小内存, 单位 MB
 * @param maxMemoryMb       最大内存, 单位 MB
 * @param port              服务端口
 * @param maxPlayers        最大玩家数
 * @param runStatus         运行状态编码
 * @param runtimeEpoch      后端启动标识
 * @param runtimeVersion    实例运行信息版本
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Builder
public record InstanceListVO(
    String id,
    String coreId,
    String javaEnvironmentId,
    String javaVersion,
    String name,
    int type,
    String gameVersion,
    int coreType,
    int minMemoryMb,
    int maxMemoryMb,
    int port,
    int maxPlayers,
    int runStatus,
    String runtimeEpoch,
    String runtimeVersion
) {}
