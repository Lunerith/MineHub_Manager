package com.minehub.minecraftmanager.admin.core.interfaces.vo;

import lombok.Builder;

import java.time.Instant;

/**
 * 返回核心信息
 *
 * @param id            核心 ID
 * @param name          核心名称
 * @param coreType      核心类型编码
 * @param gameVersion   Minecraft 游戏版本
 * @param filePath      核心文件相对路径
 * @param description   核心备注
 * @param createTime    创建时间
 * @param updateTime    更新时间
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Builder
public record CoreVO(String id, String name, int coreType, String gameVersion, String filePath, String description, Instant createTime, Instant updateTime) {}
