package com.minehub.minecraftmanager.admin.common.interfaces.http.response;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 定义管理端接口的通用响应码和默认消息
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Getter
@RequiredArgsConstructor
public enum ResponseCode {

    SUCCESS(0, "操作成功"),
    BAD_REQUEST(400, "请求参数错误"),
    UNAUTHORIZED(401, "请先登录"),
    NOT_FOUND(404, "请求的资源不存在"),
    INTERNAL_ERROR(500, "服务器内部错误");

    // 接口响应码
    private final int code;

    // 面向调用方的默认消息
    private final String message;
}
