package com.minehub.minecraftmanager.admin.instance.application.input;

import java.util.List;

/**
 * 承载单例服配置创建和更新所需的应用输入
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

public record InstanceConfigInput(
        String name,
        int minMemoryMb,
        int maxMemoryMb,
        List<String> jvmArguments,
        int port,
        int maxPlayers,
        int enableWhitelist,
        int onlineMode
) {}
