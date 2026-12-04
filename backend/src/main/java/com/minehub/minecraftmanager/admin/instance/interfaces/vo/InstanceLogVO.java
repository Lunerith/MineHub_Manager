package com.minehub.minecraftmanager.admin.instance.interfaces.vo;

import lombok.Builder;

/**
 * 表示实例实时日志片段
 *
 * @param instanceId 实例 ID
 * @param generation 缓存标识
 * @param sequence   日志序号
 * @param stream     输出流类型
 * @param content    日志文本片段
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Builder(toBuilder = true)
public record InstanceLogVO(String instanceId, String generation, String sequence, String stream, String content) {}
