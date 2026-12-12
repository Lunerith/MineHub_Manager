package com.minehub.minecraftmanager.admin.core.interfaces.vo;

import com.minehub.minecraftmanager.admin.core.domain.enums.CoreType;
import lombok.Builder;

import java.time.Instant;

/**
 * 核心详情响应
 *
 * @param id              核心 ID
 * @param coreName        核心名称
 * @param coreType        核心类型编码
 * @param coreCategory    核心分类
 * @param coreGameVersion 核心支持的游戏版本
 * @param corePath        核心文件路径
 * @param coreDescription 核心描述
 * @param createTime      创建时间
 * @param updateTime      更新时间
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Builder
public record CoreVO(
    String id,
    String coreName,
    String coreType,
    CoreType.Type coreCategory,
    String coreGameVersion,
    String corePath,
    String coreDescription,
    Instant createTime,
    Instant updateTime
) {}
