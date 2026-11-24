package com.minehub.minecraftmanager.admin.common.Infrastructure.handler;

import com.minehub.minecraftmanager.admin.instance.application.service.InstanceConfigService;
import com.minehub.minecraftmanager.admin.instance.domain.exception.InstanceConfigConflictException;
import com.minehub.minecraftmanager.admin.instance.domain.exception.InstanceConfigNotFoundException;
import com.minehub.minecraftmanager.admin.instance.domain.exception.InstanceConfigValidationException;
import com.minehub.minecraftmanager.admin.instance.interfaces.controller.InstanceConfigController;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

/**
 * 验证全局异常处理器对实例异常的响应
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

class GlobalExceptionHandlerTest {

    private InstanceConfigService service;
    private MockMvc mvc;

    /** 准备实例接口及全局异常处理器 */
    @BeforeEach
    void setUp() {
        service = mock(InstanceConfigService.class);
        mvc = MockMvcBuilders.standaloneSetup(new InstanceConfigController(service))
                .setControllerAdvice(new GlobalExceptionHandler()).build();
    }

    /** 实例异常返回对应的状态码和提示 */
    @Test
    void handlesInstanceExceptions() throws Exception {
        when(service.findById(1L)).thenThrow(new InstanceConfigValidationException("配置无效"));
        when(service.findById(2L)).thenThrow(new InstanceConfigConflictException("配置冲突"));
        when(service.findById(3L)).thenThrow(new InstanceConfigNotFoundException());

        assertResponse(mvc.perform(get("/api/instances/1")).andReturn(), 400, "配置无效");
        assertResponse(mvc.perform(get("/api/instances/2")).andReturn(), 409, "配置冲突");
        assertResponse(mvc.perform(get("/api/instances/3")).andReturn(), 404, "单例服配置不存在");
    }

    /** 请求体未知字段保留具体校验提示 */
    @Test
    void preservesWrappedValidationMessage() throws Exception {
        MvcResult result = mvc.perform(post("/api/instances").contentType(MediaType.APPLICATION_JSON)
                .content("{\"unknown\":true}")).andReturn();
        assertResponse(result, 400, "不支持的实例配置字段: unknown");
    }

    /**
     * 校验状态码和响应中的提示信息
     *
     * @param result 接口响应
     * @param status 预期状态码
     * @param message 预期提示信息
     */
    private void assertResponse(MvcResult result, int status, String message) throws Exception {
        assertEquals(status, result.getResponse().getStatus());
        assertTrue(result.getResponse().getContentAsString(StandardCharsets.UTF_8).contains(message));
    }
}
