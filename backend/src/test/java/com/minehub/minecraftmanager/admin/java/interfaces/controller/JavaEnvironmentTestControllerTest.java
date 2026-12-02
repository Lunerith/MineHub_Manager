package com.minehub.minecraftmanager.admin.java.interfaces.controller;

import com.minehub.minecraftmanager.admin.common.infrastructure.handler.GlobalExceptionHandler;
import com.minehub.minecraftmanager.admin.java.application.service.JavaEnvironmentTestService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.nio.file.Path;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 验证 Java 环境测试接口的请求处理
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

class JavaEnvironmentTestControllerTest {

    private MockMvc mvc;

    /** 准备 Java 环境测试接口和异常处理器 */
    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.standaloneSetup(new JavaEnvironmentTestController(new JavaEnvironmentTestService()))
                .setControllerAdvice(new GlobalExceptionHandler()).build();
    }

    /** 验证可用和不存在的 Java 路径 */
    @Test
    void testsJavaEnvironment() throws Exception {
        String executable = System.getProperty("os.name").startsWith("Windows") ? "java.exe" : "java";
        String path = Path.of(System.getProperty("java.home"), "bin", executable).toString().replace("\\", "\\\\");
        mvc.perform(post("/api/java/test").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"executablePath\":\"" + path + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.available").value(true))
                .andExpect(jsonPath("$.data.detectedVersion").isNotEmpty());

        mvc.perform(post("/api/java/test").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"executablePath\":\"/minehub-nonexistent/java\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.available").value(false))
                .andExpect(jsonPath("$.data.reason").isNotEmpty());
    }

    /** 验证路径非空和长度限制 */
    @Test
    void validatesPath() throws Exception {
        mvc.perform(post("/api/java/test").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"executablePath\":\" \"}"))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/api/java/test").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"executablePath\":\"" + "a".repeat(1025) + "\"}"))
                .andExpect(status().isBadRequest());
    }
}
