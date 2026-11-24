package com.minehub.minecraftmanager.admin.instance.domain.model;

import com.minehub.minecraftmanager.admin.common.domain.enums.EnableStatus;
import com.minehub.minecraftmanager.admin.core.domain.enums.CoreType;
import com.minehub.minecraftmanager.admin.instance.domain.exception.InstanceConfigValidationException;
import lombok.Getter;

import java.time.Instant;
import java.util.List;
import java.util.Locale;

/**
 * 表示 Minecraft 单例服配置并维护其业务约束
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Getter
public class InstanceConfig {

    private final Long id;                  // 实例雪花 ID
    private final Long coreId;              // 来源核心 ID
    private final Long javaEnvironmentId;   // Java 环境 ID
    private String name;                    // 实例名称
    private final String gameVersion;       // 游戏版本
    private final CoreType coreType;        // 核心类型
    private final String coreName;          // 服务端核心文件名称
    private int minMemoryMb;                // 最小内存, 单位 MB
    private int maxMemoryMb;                // 最大内存, 单位 MB
    private List<String> jvmArguments;      // JVM 参数列表
    private int port;                       // 服务端口
    private int maxPlayers;                 // 最大玩家数
    private EnableStatus enableWhitelist;   // 白名单状态
    private EnableStatus onlineMode;        // 正版验证状态
    private final Instant createTime;       // 创建时间
    private final Instant updateTime;       // 更新时间

    /** 创建单例服配置 */
    private InstanceConfig(
        Long id,
        Long coreId,
        Long javaEnvironmentId,
        String name,
        String gameVersion,
        CoreType coreType,
        String coreName,
        int minMemoryMb,
        int maxMemoryMb,
        List<String> jvmArguments,
        int port,
        int maxPlayers,
        EnableStatus enableWhitelist,
        EnableStatus onlineMode,
        Instant createTime,
        Instant updateTime
    ) {
        this.id = id;
        this.coreId = coreId;
        this.javaEnvironmentId = javaEnvironmentId;
        this.createTime = createTime;
        this.updateTime = updateTime;
        this.gameVersion = gameVersion == null ? null : gameVersion.trim();
        this.coreType = coreType;
        this.coreName = normalizeCoreName(coreName);
        applySettings(name, minMemoryMb, maxMemoryMb, jvmArguments, port, maxPlayers, enableWhitelist, onlineMode);
    }

    /**
     * 创建单例服配置
     *
     * @param name             实例名称
     * @param coreId           来源核心 ID
     * @param javaEnvironmentId Java 环境 ID
     * @param gameVersion      游戏版本
     * @param coreType         核心类型
     * @param coreName         服务端核心文件名称
     * @param minMemoryMb      最小内存
     * @param maxMemoryMb      最大内存
     * @param jvmArguments     JVM 参数列表
     * @param port             服务端口
     * @param maxPlayers       最大玩家数
     * @param enableWhitelist  白名单状态
     * @param onlineMode       正版验证状态
     */
    public static InstanceConfig create(
            String name,
            Long coreId,
            Long javaEnvironmentId,
            String gameVersion,
            CoreType coreType,
            String coreName,
            int minMemoryMb,
            int maxMemoryMb,
            List<String> jvmArguments,
            int port,
            int maxPlayers,
            EnableStatus enableWhitelist,
            EnableStatus onlineMode
    ) {
        return new InstanceConfig(
                null,
                coreId,
                javaEnvironmentId,
                name,
                gameVersion,
                coreType,
                coreName,
                minMemoryMb,
                maxMemoryMb,
                jvmArguments,
                port,
                maxPlayers,
                enableWhitelist,
                onlineMode,
                null,
                null
        );
    }

    /** 从持久化数据恢复单例服配置 */
    public static InstanceConfig restore(
            Long id,
            Long coreId,
            Long javaEnvironmentId,
            String name,
            String gameVersion,
            CoreType coreType,
            String coreName,
            int minMemoryMb,
            int maxMemoryMb,
            List<String> jvmArguments,
            int port,
            int maxPlayers,
            EnableStatus enableWhitelist,
            EnableStatus onlineMode,
            Instant createTime,
            Instant updateTime
    ) {
        return new InstanceConfig(
                id,
                coreId,
                javaEnvironmentId,
                name,
                gameVersion,
                coreType,
                coreName,
                minMemoryMb,
                maxMemoryMb,
                jvmArguments,
                port,
                maxPlayers,
                enableWhitelist,
                onlineMode,
                createTime,
                updateTime
        );
    }

    /** 修改单例服配置 */
    public void update(
            String name,
            int minMemoryMb,
            int maxMemoryMb,
            List<String> jvmArguments,
            int port,
            int maxPlayers,
            EnableStatus enableWhitelist,
            EnableStatus onlineMode
    ) {
        applySettings(
                name,
                minMemoryMb,
                maxMemoryMb,
                jvmArguments,
                port,
                maxPlayers,
                enableWhitelist,
                onlineMode
        );
    }

    /** 应用并校验可编辑配置 */
    private void applySettings(
            String name,
            int minMemoryMb,
            int maxMemoryMb,
            List<String> jvmArguments,
            int port,
            int maxPlayers,
            EnableStatus enableWhitelist,
            EnableStatus onlineMode
    ) {
        List<String> copiedJvmArguments = List.copyOf(jvmArguments);

        if (maxMemoryMb < minMemoryMb) throw new InstanceConfigValidationException("最大内存不能小于最小内存");
        if (copiedJvmArguments.stream().anyMatch(argument -> argument.startsWith("-Xms") || argument.startsWith("-Xmx"))) throw new InstanceConfigValidationException("最小和最大内存已单独配置, JVM 参数中不能重复指定 -Xms 或 -Xmx");

        this.name = name == null ? null : name.trim();
        this.minMemoryMb = minMemoryMb;
        this.maxMemoryMb = maxMemoryMb;
        this.jvmArguments = copiedJvmArguments;
        this.port = port;
        this.maxPlayers = maxPlayers;
        this.enableWhitelist = enableWhitelist;
        this.onlineMode = onlineMode;
    }

    /** 校验并规范化核心文件名称 */
    private String normalizeCoreName(String coreName) {
        String normalized = coreName == null ? null : coreName.trim();
        if (normalized != null && (normalized.contains("/") || normalized.contains("\\") || !normalized.toLowerCase(Locale.ROOT).endsWith(".jar"))) throw new InstanceConfigValidationException("服务端核心名称必须是 JAR 文件名, 不能包含目录路径");
        return normalized;
    }
}
