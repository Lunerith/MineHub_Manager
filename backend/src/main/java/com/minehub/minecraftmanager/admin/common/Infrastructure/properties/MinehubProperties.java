package com.minehub.minecraftmanager.admin.common.Infrastructure.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.nio.file.Path;

/**
 * 绑定 MineHub 应用配置
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@ConfigurationProperties(prefix = "minehub")
public record MinehubProperties(Path dataDir) {

    /** 获取规范化的应用数据根目录 */
    public Path dataRoot() {
        return dataDir.toAbsolutePath().normalize();
    }
}
