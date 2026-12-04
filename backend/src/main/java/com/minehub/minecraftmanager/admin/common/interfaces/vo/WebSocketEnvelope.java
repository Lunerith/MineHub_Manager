package com.minehub.minecraftmanager.admin.common.interfaces.vo;

import lombok.Builder;

import java.time.Instant;

/**
 * 封装模块事件的统一 WebSocket 信封
 *
 * @param module    模块标识
 * @param type      数据类型
 * @param event     事件类型
 * @param data      事件数据
 * @param timestamp 事件时间
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Builder
public record WebSocketEnvelope<T>(String module, String type, String event, T data, Instant timestamp) {}
