package com.minehub.minecraftmanager.admin.common.infrastructure.results;

import lombok.Getter;

/**
 * 定义接口通用响应码
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Getter
public enum ResultCode {

    SUCCESS(200, "操作成功"),
    BAD_REQUEST(400, "请求参数错误"),
    UNAUTHORIZED(401, "请先登录"),
    FORBIDDEN(403, "无权执行此操作"),
    NOT_FOUND(404, "请求的资源不存在"),
    CONFLICT(409, "请求与现有数据冲突"),
    INTERNAL_ERROR(500, "服务器内部错误");

    private final int code;         // 响应码
    private final String message;   // 默认提示信息

    /**
     * 创建响应码
     *
     * @param code    响应码
     * @param message 默认提示信息
     */
    ResultCode(int code, String message) {
        this.code = code;
        this.message = message;
    }
}
