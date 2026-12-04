package com.minehub.minecraftmanager.admin.instance.interfaces.vo;

import lombok.Builder;

import java.time.Instant;
import java.util.List;

/**
 * 返回实例配置和运行信息
 *
 * @param id                实例 ID
 * @param coreId            来源核心 ID
 * @param javaEnvironmentId Java 环境 ID
 * @param javaVersion       Java 版本
 * @param name              实例名称
 * @param type              实例类型编码
 * @param gameVersion       游戏版本
 * @param coreType          核心类型编码
 * @param coreName          服务端核心文件名称
 * @param workingDirectory  实例工作目录
 * @param minMemoryMb       最小内存, 单位 MB
 * @param maxMemoryMb       最大内存, 单位 MB
 * @param jvmArguments      JVM 参数列表
 * @param port              服务端口
 * @param maxPlayers        最大玩家数
 * @param enableWhitelist   白名单状态编码
 * @param onlineMode        正版验证状态编码
 * @param runStatus         运行状态编码
 * @param exitCode          进程退出码
 * @param errorMessage      错误信息
 * @param stopTimedOut      是否关服超时
 * @param runtimeEpoch      后端启动标识
 * @param runtimeVersion    实例运行信息版本
 * @param createTime        创建时间
 * @param updateTime        更新时间
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Builder
public record InstanceVO(
    String id,
    String coreId,
    String javaEnvironmentId,
    String javaVersion,
    String name,
    int type,
    String gameVersion,
    int coreType,
    String coreName,
    String workingDirectory,
    int minMemoryMb,
    int maxMemoryMb,
    List<String> jvmArguments,
    int port,
    int maxPlayers,
    int enableWhitelist,
    int onlineMode,
    int runStatus,
    Integer exitCode,
    String errorMessage,
    boolean stopTimedOut,
    String runtimeEpoch,
    String runtimeVersion,
    Instant createTime,
    Instant updateTime
) {}
