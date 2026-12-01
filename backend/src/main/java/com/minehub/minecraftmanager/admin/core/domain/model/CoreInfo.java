package com.minehub.minecraftmanager.admin.core.domain.model;

import com.minehub.minecraftmanager.admin.core.domain.enums.CoreType;
import lombok.Builder;

import java.time.Instant;

/**
 * 表示服务端核心信息
 *
 * @param id          核心 ID
 * @param name        核心名称
 * @param coreType    核心类型
 * @param gameVersion Minecraft 游戏版本
 * @param filePath    核心文件相对路径
 * @param description 核心备注
 * @param createTime  创建时间
 * @param updateTime  更新时间
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Builder(toBuilder = true)
public record CoreInfo(Long id, String name, CoreType coreType, String gameVersion, String filePath, String description, Instant createTime, Instant updateTime) {}
