package com.minehub.minecraftmanager.admin.java.interfaces.vo;

import lombok.Builder;

/**
 * 返回 Java 环境可用性测试结果
 *
 * @param available       Java 环境是否可用
 * @param detectedVersion 检测到的 Java 版本
 * @param reason          测试失败原因
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Builder
public record JavaEnvironmentTestVO(boolean available, String detectedVersion, String reason) {}
