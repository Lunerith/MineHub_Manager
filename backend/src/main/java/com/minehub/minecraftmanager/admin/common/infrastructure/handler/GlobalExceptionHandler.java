package com.minehub.minecraftmanager.admin.common.infrastructure.handler;

import com.minehub.minecraftmanager.admin.common.domain.exception.BusinessException;
import com.minehub.minecraftmanager.admin.common.interfaces.vo.Result;
import com.minehub.minecraftmanager.admin.common.domain.enums.ResultCode;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/**
 * 统一处理接口异常并封装响应
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 处理业务异常
     *
     * @param exception 业务异常
     */
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<Result<Void>> handleBusinessException(BusinessException exception) {
        ResultCode resultCode = exception.getResultCode();
        String message = StringUtils.hasText(exception.getMessage()) ? exception.getMessage() : resultCode.getMessage();
        return ResponseEntity.status(HttpStatusCode.valueOf(resultCode.getCode()))
            .body(Result.error(resultCode, message));
    }

    /** 处理上传请求缺少文件的异常 */
    @ExceptionHandler(MissingServletRequestPartException.class)
    public ResponseEntity<Result<Void>> handleMissingRequestPart() {
        return ResponseEntity.status(HttpStatusCode.valueOf(ResultCode.BAD_REQUEST.getCode()))
                .body(Result.error(ResultCode.BAD_REQUEST, "缺少上传文件"));
    }

    /** 处理上传文件过大的异常 */
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<Result<Void>> handleMaxUploadSizeExceeded() {
        return ResponseEntity.status(HttpStatusCode.valueOf(ResultCode.BAD_REQUEST.getCode()))
                .body(Result.error(ResultCode.BAD_REQUEST, "上传文件超过大小限制"));
    }

    /** 处理请求体解析异常 */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Result<Void>> handleHttpMessageNotReadable() {
        ResultCode resultCode = ResultCode.BAD_REQUEST;
        return ResponseEntity.status(HttpStatusCode.valueOf(resultCode.getCode()))
                .body(Result.error(resultCode, resultCode.getMessage()));
    }

    /** 处理请求参数缺失或类型不匹配异常 */
    @ExceptionHandler({MissingServletRequestParameterException.class, MethodArgumentTypeMismatchException.class})
    public ResponseEntity<Result<Void>> handleInvalidRequestParameter() {
        ResultCode resultCode = ResultCode.BAD_REQUEST;
        return ResponseEntity.status(HttpStatusCode.valueOf(resultCode.getCode()))
                .body(Result.error(resultCode, resultCode.getMessage()));
    }

    /** 处理未找到请求资源异常 */
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<Result<Void>> handleNoResourceFound() {
        ResultCode resultCode = ResultCode.NOT_FOUND;
        return ResponseEntity.status(HttpStatusCode.valueOf(resultCode.getCode()))
                .body(Result.error(resultCode, resultCode.getMessage()));
    }

    /**
     * 处理方法参数校验异常
     *
     * @param exception 参数校验异常
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<Result<Void>> handleConstraintViolation(ConstraintViolationException exception) {
        ResultCode resultCode = ResultCode.BAD_REQUEST;
        String message = StringUtils.hasText(exception.getMessage()) ? exception.getMessage() : resultCode.getMessage();
        return ResponseEntity.status(HttpStatusCode.valueOf(resultCode.getCode()))
            .body(Result.error(resultCode, message));
    }

    /**
     * 处理请求对象校验异常
     *
     * @param exception 参数校验异常
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Result<Void>> handleMethodArgumentNotValid(MethodArgumentNotValidException exception) {
        String message = exception.getBindingResult().getFieldErrors().stream()
            .map(DefaultMessageSourceResolvable::getDefaultMessage)
            .filter(StringUtils::hasText)
            .findFirst()
            .orElse(ResultCode.BAD_REQUEST.getMessage());
        ResultCode resultCode = ResultCode.BAD_REQUEST;
        String responseMessage = StringUtils.hasText(message) ? message : resultCode.getMessage();
        return ResponseEntity.status(HttpStatusCode.valueOf(resultCode.getCode()))
            .body(Result.error(resultCode, responseMessage));
    }

    /**
     * 处理未预期异常
     *
     * @param exception 未预期异常
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Result<Void>> handleUnexpectedException(Exception exception) {
        log.error("接口处理发生未预期异常", exception);
        ResultCode resultCode = ResultCode.INTERNAL_ERROR;
        return ResponseEntity.status(HttpStatusCode.valueOf(resultCode.getCode()))
                .body(Result.error(resultCode, resultCode.getMessage()));
    }
}
