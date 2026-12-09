package com.minehub.minecraftmanager.admin.instance.interfaces.vo;

import lombok.Builder;

import java.util.List;

/**
 * 实例历史日志响应
 *
 * @param generation 日志文件标识
 * @param offset     本次读取结束后的文件字节位置
 * @param entries    本次读取到的日志列表
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Builder
public record InstanceLogSnapshotVO(
    String generation,
    String offset,
    List<InstanceLogVO> entries
) {}
