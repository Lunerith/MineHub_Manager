package com.minehub.minecraftmanager.admin.common.Infrastructure.results;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 全局响应码定义
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Getter
@AllArgsConstructor
public enum ResultCode {

    SUCCESS(200, "操作成功"),
    BAD_REQUEST(400, "请求参数错误"),
    UNAUTHORIZED(401, "未登录或认证已过期"),
    FORBIDDEN(403, "无权限访问该资源"),
    NOT_FOUND(404, "请求的资源不存在"),
    VALIDATION_ERROR(422, "参数校验失败"),
    TOO_MANY_REQUESTS(429, "请求过于频繁，请稍后再试"),
    INTERNAL_SERVER_ERROR(500, "服务器内部错误"),
    SERVICE_UNAVAILABLE(503, "服务暂时不可用");

    private final int code;         // 响应码
    private final String message;   // 响应消息
}
