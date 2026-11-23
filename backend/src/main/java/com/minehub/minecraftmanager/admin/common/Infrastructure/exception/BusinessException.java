package com.minehub.minecraftmanager.admin.common.Infrastructure.exception;

import com.minehub.minecraftmanager.admin.common.Infrastructure.results.ResultCode;
import lombok.Getter;

/**
 * 表示业务处理中的通用异常
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Getter
public class BusinessException extends RuntimeException {

    private final ResultCode resultCode; // 业务响应码

    /**
     * 根据通用响应码创建业务异常
     *
     * @param resultCode 业务响应码
     */
    public BusinessException(ResultCode resultCode) {
        super(resultCode.getMessage());
        this.resultCode = resultCode;
    }

    /**
     * 根据响应码和自定义信息创建业务异常
     *
     * @param resultCode 业务响应码
     * @param message    异常提示信息
     */
    public BusinessException(ResultCode resultCode, String message) {
        super(message);
        this.resultCode = resultCode;
    }
}
