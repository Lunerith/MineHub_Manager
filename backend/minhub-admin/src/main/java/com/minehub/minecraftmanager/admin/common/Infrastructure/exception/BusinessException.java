package com.minehub.minecraftmanager.admin.common.Infrastructure.exception;

import com.minehub.minecraftmanager.admin.common.Infrastructure.results.ResultCode;
import lombok.Getter;

/**
 * 通用业务异常处理器
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Getter
public class BusinessException extends RuntimeException {

    // 响应码枚举
    private final ResultCode resultCode;

    /**
     * 默认消息构造业务异常
     *
     * @param resultCode 业务响应码枚举
     */
    public BusinessException(ResultCode resultCode) {
        super(resultCode.getMessage());
        this.resultCode = resultCode;
    }

    /**
     * 使用自定义消息构造业务异常
     *
     * @param resultCode 业务响应码枚举
     * @param message    自定义错误描述
     */
    public BusinessException(ResultCode resultCode, String message) {
        super(message);
        this.resultCode = resultCode;
    }
}
