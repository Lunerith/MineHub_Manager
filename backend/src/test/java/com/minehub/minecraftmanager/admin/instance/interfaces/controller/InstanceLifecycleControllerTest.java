package com.minehub.minecraftmanager.admin.instance.interfaces.controller;

import com.minehub.minecraftmanager.admin.common.domain.exception.BusinessException;
import com.minehub.minecraftmanager.admin.common.infrastructure.handler.GlobalExceptionHandler;
import com.minehub.minecraftmanager.admin.common.domain.enums.ResultCode;
import com.minehub.minecraftmanager.admin.instance.application.service.InstanceLifecycleService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 验证实例运行控制接口
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

class InstanceLifecycleControllerTest {

    private final InstanceLifecycleService service = mock(InstanceLifecycleService.class);
    private MockMvc mvc;

    /** 准备实例运行控制接口和异常处理器 */
    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.standaloneSetup(new InstanceLifecycleController(service))
            .setControllerAdvice(new GlobalExceptionHandler()).build();
    }

    /** 验证启动, 停止和重启路由 */
    @Test
    void invokesLifecycleActions() throws Exception {
        mvc.perform(post("/api/instances/1/start")).andExpect(status().isOk());
        mvc.perform(post("/api/instances/1/stop")).andExpect(status().isOk());
        mvc.perform(post("/api/instances/1/restart")).andExpect(status().isOk());
        verify(service).start(1L);
        verify(service).stop(1L);
        verify(service).restart(1L);
    }

    /** 验证命令请求和单行校验 */
    @Test
    void validatesCommand() throws Exception {
        mvc.perform(post("/api/instances/1/commands").contentType(MediaType.APPLICATION_JSON).content("{\"command\":\"say hello\"}"))
            .andExpect(status().isOk());
        verify(service).sendCommand(1L, "say hello");
        mvc.perform(post("/api/instances/1/commands").contentType(MediaType.APPLICATION_JSON).content("{\"command\":\" \"}"))
            .andExpect(status().isBadRequest());
        mvc.perform(post("/api/instances/1/commands").contentType(MediaType.APPLICATION_JSON).content("{\"command\":\"say hi\\nstop\"}"))
            .andExpect(status().isBadRequest());
    }

    /** 验证业务错误使用统一响应 */
    @Test
    void returnsBusinessError() throws Exception {
        doThrow(new BusinessException(ResultCode.CONFLICT, "实例未运行")).when(service).stop(1L);
        mvc.perform(post("/api/instances/1/stop"))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.message").value("实例未运行"));
    }
}
