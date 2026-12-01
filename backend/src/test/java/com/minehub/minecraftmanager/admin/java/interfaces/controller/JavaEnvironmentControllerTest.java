package com.minehub.minecraftmanager.admin.java.interfaces.controller;

import com.minehub.minecraftmanager.admin.common.infrastructure.handler.GlobalExceptionHandler;
import com.minehub.minecraftmanager.admin.java.application.service.JavaEnvironmentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;

/**
 * 验证 Java 环境接口的请求处理
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@SpringBootTest
class JavaEnvironmentControllerTest {

    @Autowired
    private JavaEnvironmentService service;

    private MockMvc mvc;

    /** 准备 Java 环境接口和异常处理器 */
    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.standaloneSetup(new JavaEnvironmentController(service))
                .setControllerAdvice(new GlobalExceptionHandler()).build();
    }

    /** 验证接口的增删改查和参数校验 */
    @Test
    @Transactional
    void managesJavaEnvironments() throws Exception {
        String request = "{\"javaVersion\":\"21.0.5\",\"executablePath\":\"/opt/java/bin/java\"}";
        var created = mvc.perform(post("/api/java-environments").contentType(MediaType.APPLICATION_JSON).content(request)).andReturn();
        assertEquals(200, created.getResponse().getStatus());
        Long id = service.findAll().stream().filter(item -> "/opt/java/bin/java".equals(item.getExecutablePath())).findFirst().orElseThrow().getId();
        assertTrue(created.getResponse().getContentAsString(StandardCharsets.UTF_8).contains("\"id\":\"" + id + "\""));
        assertEquals(200, mvc.perform(get("/api/java-environments")).andReturn().getResponse().getStatus());
        assertTrue(mvc.perform(get("/api/java-environments/{id}", id)).andReturn().getResponse()
                .getContentAsString(StandardCharsets.UTF_8).contains("21.0.5"));

        String updated = "{\"javaVersion\":\"21.0.6\",\"executablePath\":\"/opt/java21/bin/java\"}";
        assertEquals(200, mvc.perform(put("/api/java-environments/{id}", id).contentType(MediaType.APPLICATION_JSON)
                .content(updated)).andReturn().getResponse().getStatus());
        assertEquals("21.0.6", service.findById(id).getJavaVersion());
        assertEquals(400, mvc.perform(post("/api/java-environments").contentType(MediaType.APPLICATION_JSON)
                .content("{\"javaVersion\":\"\",\"executablePath\":\"/opt/java/bin/java\"}")).andReturn().getResponse().getStatus());
        assertEquals(400, mvc.perform(get("/api/java-environments/invalid")).andReturn().getResponse().getStatus());
        assertEquals(200, mvc.perform(delete("/api/java-environments/{id}", id)).andReturn().getResponse().getStatus());
        assertEquals(404, mvc.perform(get("/api/java-environments/{id}", id)).andReturn().getResponse().getStatus());
    }
}
