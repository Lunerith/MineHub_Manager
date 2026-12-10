package com.minehub.minecraftmanager.admin.common.domain.enums;

import com.fasterxml.jackson.annotation.JsonValue;
import lombok.RequiredArgsConstructor;

/**
 * 定义 WebSocket 消息数据类型
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@RequiredArgsConstructor
public enum MineHubType {

    LOG("LOG"),
    STATUS("STATUS");

    @JsonValue
    private final String value;
}
