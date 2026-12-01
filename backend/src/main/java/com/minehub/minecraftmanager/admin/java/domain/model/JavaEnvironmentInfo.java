package com.minehub.minecraftmanager.admin.java.domain.model;

import lombok.Builder;

import java.time.Instant;

/**
 * 表示 Java 环境信息
 *
 * @param id             Java 环境 ID
 * @param javaVersion    Java 完整版本
 * @param executablePath Java 可执行文件路径
 * @param createTime     创建时间
 * @param updateTime     更新时间
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Builder(toBuilder = true)
public record JavaEnvironmentInfo(Long id, String javaVersion, String executablePath, Instant createTime, Instant updateTime) {}
