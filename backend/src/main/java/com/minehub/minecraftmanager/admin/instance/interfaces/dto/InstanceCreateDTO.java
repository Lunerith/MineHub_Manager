package com.minehub.minecraftmanager.admin.instance.interfaces.dto;

import com.minehub.minecraftmanager.admin.instance.interfaces.validation.annotation.ValidIPv4;
import com.minehub.minecraftmanager.admin.instance.interfaces.validation.annotation.ValidMemoryRange;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * 创建实例请求
 *
 * @param name              实例名称
 * @param coreId            核心 ID
 * @param javaId            Java 环境 ID
 * @param minMemoryMb       最小内存 (MB)
 * @param maxMemoryMb       最大内存 (MB)
 * @param jvmArguments      JVM 参数列表
 * @param instanceAddress   实例 IP 地址
 * @param instancePort      服务端口
 * @param maxPlayers        最大玩家数
 * @param gameDifficulty        游戏难度
 * @param gameMode          默认游戏模式
 * @param whitelistMode     白名单开关
 * @param onlineMode        正版验证开关
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@ValidMemoryRange
public record InstanceCreateDTO(

    // 实例名称
    @NotBlank
    @Size(max = 100)
    String name,

    // 核心 ID
    @NotBlank
    String coreId,

    // Java 环境 ID
    @NotBlank
    String javaId,

    // 最小内存 (MB)
    @NotNull
    @Positive
    Integer minMemoryMb,

    // 最大内存 (MB)
    @NotNull
    @Positive
    Integer maxMemoryMb,

    // JVM 参数列表
    @NotNull
    List<@NotBlank String> jvmArguments,

    // 实例 IP 地址
    @NotBlank
    @ValidIPv4
    @Size(max = 45)
    String instanceAddress,

    // 服务端口
    @NotNull
    @Min(1)
    @Max(65535)
    Integer instancePort,

    // 最大玩家数
    @NotNull
    @Positive
    Integer maxPlayers,

    // 游戏难度
    @NotBlank
    String gameDifficulty,

    // 默认游戏模式
    @NotBlank
    String gameMode,

    // 白名单开关
    @NotNull
    @Min(0) @Max(1)
    Integer whitelistMode,

    // 正版验证开关
    @NotNull
    @Min(0) @Max(1)
    Integer onlineMode
) {}
