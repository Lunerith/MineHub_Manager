package com.minehub.minecraftmanager.admin.core.interfaces.vo;

import java.time.Instant;

/**
 * 返回核心信息
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

public record CoreVO(String id, String name, int coreType, String gameVersion, String filePath, String description, Instant createTime, Instant updateTime) {}
