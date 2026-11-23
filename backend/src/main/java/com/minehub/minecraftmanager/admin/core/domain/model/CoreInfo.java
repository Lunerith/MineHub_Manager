package com.minehub.minecraftmanager.admin.core.domain.model;

import com.minehub.minecraftmanager.admin.core.domain.enums.CoreType;

import java.time.Instant;

/**
 * 表示服务端核心信息
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

public record CoreInfo(Long id, String name, CoreType coreType, String gameVersion, String filePath,
                       String description, Instant createTime, Instant updateTime) {}
