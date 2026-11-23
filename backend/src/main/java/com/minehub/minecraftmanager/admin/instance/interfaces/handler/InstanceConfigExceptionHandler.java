package com.minehub.minecraftmanager.admin.instance.interfaces.handler;

import com.minehub.minecraftmanager.admin.common.Infrastructure.results.Result;
import com.minehub.minecraftmanager.admin.common.Infrastructure.results.ResultCode;
import com.minehub.minecraftmanager.admin.instance.domain.exception.InstanceConfigConflictException;
import com.minehub.minecraftmanager.admin.instance.domain.exception.InstanceConfigNotFoundException;
import com.minehub.minecraftmanager.admin.instance.domain.exception.InstanceConfigValidationException;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 处理单例服配置的业务异常
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Order(Ordered.HIGHEST_PRECEDENCE)
@RestControllerAdvice
public class InstanceConfigExceptionHandler {

    /**
     * 处理单例服配置校验异常
     *
     * @param exception 校验异常
     */
    @ExceptionHandler(InstanceConfigValidationException.class)
    public ResponseEntity<Result<Void>> handleValidation(InstanceConfigValidationException exception) {
        return failure(ResultCode.BAD_REQUEST, exception.getMessage());
    }

    /**
     * 处理单例服配置冲突异常
     *
     * @param exception 冲突异常
     */
    @ExceptionHandler(InstanceConfigConflictException.class)
    public ResponseEntity<Result<Void>> handleConflict(InstanceConfigConflictException exception) {
        return failure(ResultCode.CONFLICT, exception.getMessage());
    }

    /**
     * 处理单例服配置不存在异常
     *
     * @param exception 不存在异常
     */
    @ExceptionHandler(InstanceConfigNotFoundException.class)
    public ResponseEntity<Result<Void>> handleNotFound(InstanceConfigNotFoundException exception) {
        return failure(ResultCode.NOT_FOUND, exception.getMessage());
    }

    /**
     * 按响应码构造失败响应
     *
     * @param code 响应码
     * @param message 响应提示信息
     */
    private ResponseEntity<Result<Void>> failure(ResultCode code, String message) {
        return ResponseEntity.status(code.getCode()).body(Result.failure(code, message));
    }
}
