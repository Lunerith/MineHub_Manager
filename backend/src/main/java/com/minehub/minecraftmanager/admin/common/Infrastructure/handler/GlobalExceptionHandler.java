package com.minehub.minecraftmanager.admin.common.Infrastructure.handler;

import com.minehub.minecraftmanager.admin.common.domain.exception.BusinessException;
import com.minehub.minecraftmanager.admin.common.Infrastructure.results.Result;
import com.minehub.minecraftmanager.admin.common.Infrastructure.results.ResultCode;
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
     * 处理上传请求缺少文件的异常
     *
     * @param exception 上传请求异常
     */
    @ExceptionHandler(MissingServletRequestPartException.class)
    public ResponseEntity<Result<Void>> handleMissingRequestPart(MissingServletRequestPartException exception) {
        return failure(ResultCode.BAD_REQUEST, "缺少上传文件");
    }

    /**
     * 处理上传文件过大的异常
     *
     * @param exception 上传大小异常
     */
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<Result<Void>> handleMaxUploadSizeExceeded(MaxUploadSizeExceededException exception) {
        return failure(ResultCode.BAD_REQUEST, "上传文件超过大小限制");
    }

    /**
     * 处理业务异常
     *
     * @param exception 业务异常
     */
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<Result<Void>> handleBusinessException(BusinessException exception) {
        return failure(exception.getResultCode(), exception.getMessage());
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
        return failure(ResultCode.BAD_REQUEST, message);
    }

    /**
     * 处理方法参数校验异常
     *
     * @param exception 参数校验异常
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<Result<Void>> handleConstraintViolation(ConstraintViolationException exception) {
        return failure(ResultCode.BAD_REQUEST, exception.getMessage());
    }

    /**
     * 处理请求体解析异常
     *
     * @param exception 请求体解析异常
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Result<Void>> handleHttpMessageNotReadable(HttpMessageNotReadableException exception) {
        return failure(ResultCode.BAD_REQUEST, ResultCode.BAD_REQUEST.getMessage());
    }

    /**
     * 处理缺少必须参数异常
     *
     * @param exception 请求参数异常
     */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<Result<Void>> handleMissingRequestParameter(
            MissingServletRequestParameterException exception) {
        return failure(ResultCode.BAD_REQUEST, ResultCode.BAD_REQUEST.getMessage());
    }

    /**
     * 处理请求参数类型不匹配异常
     *
     * @param exception 参数类型异常
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Result<Void>> handleMethodArgumentTypeMismatch(
            MethodArgumentTypeMismatchException exception) {
        return failure(ResultCode.BAD_REQUEST, ResultCode.BAD_REQUEST.getMessage());
    }

    /**
     * 处理未找到请求资源异常
     *
     * @param exception 资源未找到异常
     */
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<Result<Void>> handleNoResourceFound(NoResourceFoundException exception) {
        return failure(ResultCode.NOT_FOUND, ResultCode.NOT_FOUND.getMessage());
    }

    /**
     * 处理未预期异常
     *
     * @param exception 未预期异常
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Result<Void>> handleUnexpectedException(Exception exception) {
        log.error("接口处理发生未预期异常", exception);
        return failure(ResultCode.INTERNAL_ERROR, ResultCode.INTERNAL_ERROR.getMessage());
    }

    /**
     * 按响应码构造统一失败响应
     *
     * @param resultCode 响应码
     * @param message    响应提示信息
     */
    private ResponseEntity<Result<Void>> failure(ResultCode resultCode, String message) {
        String responseMessage = StringUtils.hasText(message) ? message : resultCode.getMessage();
        return ResponseEntity.status(HttpStatusCode.valueOf(resultCode.getCode()))
                .body(Result.failure(resultCode, responseMessage));
    }
}
