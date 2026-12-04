package com.minehub.minecraftmanager.admin.common.interfaces.vo;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.minehub.minecraftmanager.admin.common.domain.enums.ResultCode;

/**
 * 封装接口统一响应结构
 *
 * @param code      响应码
 * @param message   响应提示信息
 * @param data      响应数据
 * @param timestamp 响应创建时间的 Unix 毫秒时间戳
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({"code", "message", "data", "timestamp"})
public record Result<T>(int code, String message, T data, long timestamp) {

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
     * 根据通用响应码创建错误响应
     *
     * @param resultCode 通用响应码
     */
    public static <T> Result<T> error(ResultCode resultCode) {
        return error(resultCode, resultCode.getMessage());
    }

    /**
     * 根据通用响应码和自定义提示创建错误响应
     *
     * @param resultCode 通用响应码
     * @param message    响应提示信息
     */
    public static <T> Result<T> error(ResultCode resultCode, String message) {
        return new Result<>(resultCode.getCode(), message, null, System.currentTimeMillis());
    }
}
