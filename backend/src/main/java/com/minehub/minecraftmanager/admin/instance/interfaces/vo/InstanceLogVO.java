package com.minehub.minecraftmanager.admin.instance.interfaces.vo;

import lombok.Builder;

/**
 * 实例进程单行日志数据
 *
 * @param instanceId 实例 ID
 * @param stream     输出流类型, stdout 或 stderr
 * @param content    不含行尾换行符的原始日志内容
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Builder
public record InstanceLogVO(
    String instanceId,
    String stream,
    String content
) {}
