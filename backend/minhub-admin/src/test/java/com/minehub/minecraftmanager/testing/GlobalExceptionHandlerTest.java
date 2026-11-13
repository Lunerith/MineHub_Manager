package com.minehub.minecraftmanager.testing;

import com.minehub.minecraftmanager.admin.common.interfaces.http.exception.GlobalExceptionHandler;

import cn.dev33.satoken.exception.NotLoginException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.mockito.Mockito.mock;

/**
 * 验证全局异常处理的 HTTP 状态和响应
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

class GlobalExceptionHandlerTest {

    private MockMvc mvc;

    /** 创建包含异常处理器的测试接口 */
    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.standaloneSetup(new TestController())
                .setControllerAdvice(new GlobalExceptionHandler()).build();
    }

    /** 验证无效参数返回统一的请求错误 */
    @Test
    void returnsBadRequestForInvalidParameters() throws Exception {
        mvc.perform(get("/test/parameter").param("number", "invalid"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").value("请求参数错误"))
                .andExpect(jsonPath("$.data").doesNotExist())
                .andExpect(jsonPath("$.timestamp").isNumber());
    }

    /** 验证无效 JSON 返回统一的请求错误 */
    @Test
    void returnsBadRequestForMalformedJson() throws Exception {
        mvc.perform(post("/test/body").contentType(MediaType.APPLICATION_JSON).content("{"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400));
    }

    /** 验证缺少参数和请求体验证失败返回统一的请求错误 */
    @Test
    void returnsBadRequestForMissingAndInvalidData() throws Exception {
        mvc.perform(get("/test/parameter"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400));
        mvc.perform(post("/test/validation").contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400));
    }

    /** 验证未预期异常不向客户端暴露内部信息 */
    @Test
    void returnsGenericErrorForUnexpectedException() throws Exception {
        mvc.perform(get("/test/error"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.code").value(500))
                .andExpect(jsonPath("$.message").value("服务器内部错误"))
                .andExpect(jsonPath("$.data").doesNotExist());
    }

    /** 验证声明的异常状态得到保留 */
    @Test
    void preservesAnnotatedExceptionStatus() throws Exception {
        mvc.perform(get("/test/conflict")).andExpect(status().isConflict());
    }

    @ResponseStatus(HttpStatus.CONFLICT)
    static class ConflictException extends RuntimeException {
    }

    /** 验证未登录异常映射到对应状态 */
    @Test
    void returnsAuthenticationError() throws Exception {
        mvc.perform(get("/test/login"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value(401));
    }

    /** 验证未映射的框架异常保留原有状态和响应头 */
    @Test
    void preservesUnsupportedMethodStatus() throws Exception {
        mvc.perform(post("/test/error"))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(header().string("Allow", "GET"));
    }

    /** 提供异常处理测试接口 */
    @RestController
    static class TestController {

        /**
         * 接收数字参数
         *
         * @param number 数字参数
         */
        @GetMapping("/test/parameter")
        public int parameter(@RequestParam int number) {
            return number;
        }

        /**
         * 接收 JSON 数据
         *
         * @param body 请求数据
         */
        @org.springframework.web.bind.annotation.PostMapping("/test/body")
        public String body(@RequestBody java.util.Map<String, Object> body) {
            return "ok";
        }

        /**
         * 校验请求数据
         *
         * @param body 待校验的请求数据
         */
        @org.springframework.web.bind.annotation.PostMapping("/test/validation")
        public String validation(@Valid @RequestBody ValidationBody body) {
            return body.name();
        }

        /** 抛出未预期异常 */
        @GetMapping("/test/error")
        public void error() {
            throw new IllegalStateException("内部细节");
        }

        /** 抛出冲突异常 */
        @GetMapping("/test/conflict")
        public void conflict() {
            throw new ConflictException();
        }

        /** 抛出未登录异常 */
        @GetMapping("/test/login")
        public void login() {
            throw mock(NotLoginException.class);
        }

    }

    /** 提供请求体验证字段 */
    record ValidationBody(@NotBlank String name) {
    }
}
