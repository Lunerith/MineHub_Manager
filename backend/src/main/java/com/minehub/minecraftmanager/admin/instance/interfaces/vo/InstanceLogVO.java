package com.minehub.minecraftmanager.admin.instance.interfaces.vo;

import lombok.Builder;

/**
 * 表示实例实时日志片段
 *
 * @param instanceId 实例 ID
 * @param stream     输出流类型
 * @param content    日志文本片段
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Builder
public record InstanceLogVO(String instanceId, String stream, String content) {}
