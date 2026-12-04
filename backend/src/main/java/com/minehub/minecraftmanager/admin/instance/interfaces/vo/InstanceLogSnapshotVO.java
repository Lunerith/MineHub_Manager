package com.minehub.minecraftmanager.admin.instance.interfaces.vo;

import java.util.List;

/**
 * 表示实例日志快照
 *
 * @param generation 缓存标识
 * @param reset      请求的缓存标识或序号已失效
 * @param truncated  请求的日志已被部分淘汰
 * @param entries    日志片段
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

public record InstanceLogSnapshotVO(String generation, boolean reset, boolean truncated, List<InstanceLogVO> entries) {}
