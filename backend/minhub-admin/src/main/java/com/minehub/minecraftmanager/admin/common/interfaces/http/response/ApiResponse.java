package com.minehub.minecraftmanager.admin.common.interfaces.http.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.Getter;

/**
 * 封装管理端接口响应
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Getter
@JsonPropertyOrder({"code", "message", "data", "timestamp"})
public final class ApiResponse<T> {

    // 应用响应码
    private final int code;

    // 面向调用方的消息
    private final String message;

    // 接口返回的数据
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private final T data;

    // 响应创建时间, 单位为毫秒
    private final long timestamp;

    /**
     * 构造接口响应
     *
     * @param responseCode 响应码和默认消息
     * @param data        响应数据
     */
    private ApiResponse(ResponseCode responseCode, T data) {
        this.code = responseCode.getCode();
        this.message = responseCode.getMessage();
        this.data = data;
        this.timestamp = System.currentTimeMillis();
    }

    /** 创建不包含数据的成功响应 */
    public static ApiResponse<Void> success() {
        return success(null);
    }

    /**
     * 创建包含数据的成功响应
     *
     * @param data 响应数据
     */
    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>(ResponseCode.SUCCESS, data);
    }

    /**
     * 根据响应码创建错误响应
     *
     * @param responseCode 错误响应码
     */
    public static <T> ApiResponse<T> error(ResponseCode responseCode) {
        if (responseCode == null || responseCode == ResponseCode.SUCCESS) {
            throw new IllegalArgumentException("错误响应必须使用有效的错误响应码");
        }
        return new ApiResponse<>(responseCode, null);
    }
}
