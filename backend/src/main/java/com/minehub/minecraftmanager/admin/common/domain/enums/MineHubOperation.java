package com.minehub.minecraftmanager.admin.common.domain.enums;

import com.fasterxml.jackson.annotation.JsonValue;
import lombok.RequiredArgsConstructor;

/**
 * 定义 WebSocket 消息操作类型
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@RequiredArgsConstructor
public enum MineHubOperation {

    APPENDED("APPENDED"),
    CHANGED("CHANGED");

    @JsonValue
    private final String value;
}
