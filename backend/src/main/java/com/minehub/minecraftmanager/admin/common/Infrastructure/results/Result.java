package com.minehub.minecraftmanager.admin.common.Infrastructure.results;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 封装接口统一响应结构
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Getter
@JsonInclude(JsonInclude.Include.NON_NULL)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@JsonPropertyOrder({"code", "message", "data", "timestamp"})
public class Result<T> {

    private final int code;          // 响应码
    private final String message;    // 响应提示信息
    private final T data;            // 响应数据
    private final long timestamp;    // 响应创建时间的 Unix 毫秒时间戳

    /** 创建成功响应 */
    public static <T> Result<T> success() {
        return success(null);
    }

    /**
     * 创建带数据的成功响应
     *
     * @param data 响应数据
     */
    public static <T> Result<T> success(T data) {
        return success(ResultCode.SUCCESS.getMessage(), data);
    }

    /**
     * 创建带自定义提示和数据的成功响应
     *
     * @param message 响应提示信息
     * @param data    响应数据
     */
    public static <T> Result<T> success(String message, T data) {
        return new Result<>(ResultCode.SUCCESS.getCode(), message, data, System.currentTimeMillis());
    }

    /**
     * 根据通用响应码创建失败响应
     *
     * @param resultCode 通用响应码
     */
    public static <T> Result<T> failure(ResultCode resultCode) {
        return failure(resultCode, resultCode.getMessage());
    }

    /**
     * 根据通用响应码和自定义提示创建失败响应
     *
     * @param resultCode 通用响应码
     * @param message    响应提示信息
     */
    public static <T> Result<T> failure(ResultCode resultCode, String message) {
        return new Result<>(resultCode.getCode(), message, null, System.currentTimeMillis());
    }
}
