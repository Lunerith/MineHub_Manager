package com.minehub.minecraftmanager.admin.common.interfaces.http.exception;

import cn.dev33.satoken.exception.NotLoginException;
import com.minehub.minecraftmanager.admin.common.interfaces.http.response.ApiResponse;
import com.minehub.minecraftmanager.admin.common.interfaces.http.response.ResponseCode;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/**
 * 将接口异常转换为统一响应
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    /**
     * 将常见 MVC 请求异常转换为统一响应并保留 HTTP 状态
     *
     * @param exception 请求异常
     * @param body      框架生成的响应体
     * @param headers   响应头
     * @param status    HTTP 状态
     * @param request   当前请求
     */
    @Override
    protected ResponseEntity<Object> handleExceptionInternal(
        @NonNull Exception exception, Object body,
        @NonNull HttpHeaders headers, HttpStatusCode status,
        @NonNull WebRequest request) {
        ResponseCode code = switch (status.value()) {
            case 400 -> ResponseCode.BAD_REQUEST;
            case 401 -> ResponseCode.UNAUTHORIZED;
            case 404 -> ResponseCode.NOT_FOUND;
            case 500 -> ResponseCode.INTERNAL_ERROR;
            default -> null;
        };
        if (code == null) return super.handleExceptionInternal(exception, body, headers, status, request);
        return super.handleExceptionInternal(exception, ApiResponse.error(code), headers, status, request);
    }

    /** 处理未登录异常 */
    @ExceptionHandler(NotLoginException.class)
    public ResponseEntity<ApiResponse<Void>> handleNotLogin() {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(ApiResponse.error(ResponseCode.UNAUTHORIZED));
    }

    /**
     * 处理未预期异常
     *
     * @param exception 未预期异常
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleUnexpected(Exception exception) throws Exception {
        if (AnnotatedElementUtils.hasAnnotation(exception.getClass(), ResponseStatus.class)) throw exception;
        StackTraceElement[] stack = exception.getStackTrace();
        log.error("接口处理发生未预期异常, 类型: {}, 位置: {}", exception.getClass().getName(),
                stack.length == 0 ? "未知" : stack[0]);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ApiResponse.error(ResponseCode.INTERNAL_ERROR));
    }
}
