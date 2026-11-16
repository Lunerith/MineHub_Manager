package com.minehub.minecraftmanager.admin.interfaces.handler;

import com.minehub.minecraftmanager.admin.interfaces.exception.BusinessException;
import com.minehub.minecraftmanager.admin.interfaces.results.Result;
import com.minehub.minecraftmanager.admin.interfaces.results.ResultCode;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.validation.ObjectError;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 全局异常处理器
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
     * @param e       业务异常
     * @param request 当前请求
     */
    @ExceptionHandler(BusinessException.class)
    public Result<?> handleBusinessException(BusinessException e, HttpServletRequest request) {
        log.warn("业务异常, 链路: {}, 响应码: {}, 信息: {}",
            request.getRequestURI(),
            e.getResultCode().getCode(),
            e.getMessage());
        return Result.error(e.getResultCode(), e.getMessage());
    }

    /**
     * 处理请求参数校验失败
     *
     * @param e       参数校验异常
     * @param request 当前请求
     */
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result<?> handleMethodArgumentNotValid(MethodArgumentNotValidException e, HttpServletRequest request) {
        String message = e.getBindingResult().getAllErrors().stream()
            .map(ObjectError::getDefaultMessage)
            .filter(Objects::nonNull)
            .filter(value -> !value.isBlank())
            .collect(Collectors.joining("; "));
        if (message.isEmpty()) message = ResultCode.VALIDATION_ERROR.getMessage();
        log.warn("参数校验异常, 链路: {}, 消息: {}", request.getRequestURI(), message);
        return Result.error(ResultCode.VALIDATION_ERROR, message);
    }

    /**
     * 处理表单参数绑定失败
     *
     * @param e       参数绑定异常
     * @param request 当前请求
     */
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(BindException.class)
    public Result<?> handleBindException(BindException e, HttpServletRequest request) {
        String message = e.getAllErrors().stream()
            .map(ObjectError::getDefaultMessage)
            .filter(Objects::nonNull)
            .filter(value -> !value.isBlank())
            .collect(Collectors.joining("; "));
        if (message.isEmpty()) message = ResultCode.VALIDATION_ERROR.getMessage();
        log.warn("表单绑定异常, 链路: {}, 消息, {}", request.getRequestURI(), message);
        return Result.error(ResultCode.VALIDATION_ERROR, message);
    }

    /**
     * 处理缺少必填请求参数
     *
     * @param e       缺少请求参数异常
     * @param request 当前请求
     */
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public Result<?> handleMissingParam(MissingServletRequestParameterException e, HttpServletRequest request) {
        log.warn("缺少请求参数, 链路: {}, 参数: {}", request.getRequestURI(), e.getParameterName());
        return Result.error(ResultCode.BAD_REQUEST, "缺少必填参数: " + e.getParameterName());
    }

    /**
     * 处理请求参数类型不匹配
     *
     * @param e       参数类型不匹配异常
     * @param request 当前请求
     */
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public Result<?> handleMethodArgumentTypeMismatch(MethodArgumentTypeMismatchException e, HttpServletRequest request) {
        log.warn("请求参数类型异常, 链路: {}, 参数: {}", request.getRequestURI(), e.getName());
        return Result.error(ResultCode.BAD_REQUEST, "请求参数类型错误: " + e.getName());
    }

    /**
     * 处理请求体解析失败
     *
     * @param e       请求体读取异常
     * @param request 当前请求
     */
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public Result<?> handleHttpMessageNotReadable(HttpMessageNotReadableException e, HttpServletRequest request) {
        log.warn("请求体解析异常, 链路: {}, 类型: {}", request.getRequestURI(), e.getClass().getSimpleName());
        return Result.error(ResultCode.BAD_REQUEST, ResultCode.BAD_REQUEST.getMessage());
    }

    /**
     * 处理请求方法不支持
     *
     * @param e       请求方法不支持异常
     * @param request 当前请求
     */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<Result<?>> handleMethodNotSupported(HttpRequestMethodNotSupportedException e, HttpServletRequest request) {
        log.warn("请求方法不支持, 链路: {}, 方法: {}", request.getRequestURI(), e.getMethod());
        return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED).headers(e.getHeaders())
            .body(Result.error(ResultCode.BAD_REQUEST, "不支持的请求方法"));
    }

    /**
     * 处理请求媒体类型不支持
     *
     * @param e       请求媒体类型不支持异常
     * @param request 当前请求
     */
    @ResponseStatus(HttpStatus.UNSUPPORTED_MEDIA_TYPE)
    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public Result<?> handleMediaTypeNotSupported(HttpMediaTypeNotSupportedException e, HttpServletRequest request) {
        log.warn("请求媒体类型不支持, 链路: {}, 类型: {}", request.getRequestURI(), e.getContentType());
        return Result.error(ResultCode.BAD_REQUEST, "不支持的请求媒体类型");
    }

    /**
     * 处理请求资源不存在
     *
     * @param e       资源不存在异常
     * @param request 当前请求
     */
    @ResponseStatus(HttpStatus.NOT_FOUND)
    @ExceptionHandler(NoResourceFoundException.class)
    public Result<?> handleNoResourceFound(NoResourceFoundException e, HttpServletRequest request) {
        log.warn("资源不存在, 链路: {}", request.getRequestURI());
        return Result.error(ResultCode.NOT_FOUND, ResultCode.NOT_FOUND.getMessage());
    }

    /**
     * 处理未被其他方法捕获的异常
     *
     * @param e       未处理的异常
     * @param request 当前请求
     */
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    @ExceptionHandler(Exception.class)
    public Result<?> handleException(Exception e, HttpServletRequest request) {
        log.error("服务器内部异常, 链路: {}", request.getRequestURI(), e);
        return Result.error(ResultCode.INTERNAL_SERVER_ERROR, ResultCode.INTERNAL_SERVER_ERROR.getMessage());
    }

}
