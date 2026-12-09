package com.minehub.minecraftmanager.admin.instance.interfaces.vo;

import lombok.Builder;

/**
 * 实例单条日志响应
 *
 * @param instanceId 实例 ID
 * @param generation 日志文件标识
 * @param offset     当前日志结束后的文件字节位置
 * @param content    日志内容
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Builder
public record InstanceLogVO(
    String instanceId,
    String generation,
    String offset,
    String content
) {}
