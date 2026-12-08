package com.minehub.minecraftmanager.admin.java.interfaces.vo;

import lombok.Builder;

import java.time.Instant;

/**
 * Java 环境详情响应
 *
 * @param id              Java 环境 ID
 * @param javaName        Java 名称
 * @param javaVersion     Java 版本
 * @param javaPath        Java 可执行文件路径
 * @param javaDescription Java 描述
 * @param createTime      创建时间
 * @param updateTime      更新时间
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Builder
public record JavaVO(
    String id,
    String javaName,
    String javaVersion,
    String javaPath,
    String javaDescription,
    Instant createTime,
    Instant updateTime
) {}
