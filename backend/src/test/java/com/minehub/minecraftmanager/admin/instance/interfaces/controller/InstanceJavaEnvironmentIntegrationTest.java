package com.minehub.minecraftmanager.admin.instance.interfaces.controller;

import com.minehub.minecraftmanager.admin.common.infrastructure.handler.GlobalExceptionHandler;
import com.minehub.minecraftmanager.admin.core.application.service.CoreService;
import com.minehub.minecraftmanager.admin.core.domain.enums.CoreType;
import com.minehub.minecraftmanager.admin.core.domain.model.CoreInfo;
import com.minehub.minecraftmanager.admin.instance.application.assembler.InstanceConfigAssembler;
import com.minehub.minecraftmanager.admin.instance.application.directory.InstanceCoreFileManager;
import com.minehub.minecraftmanager.admin.instance.application.directory.InstanceDirectoryDeletionManager;
import com.minehub.minecraftmanager.admin.instance.application.service.InstanceConfigService;
import com.minehub.minecraftmanager.admin.instance.domain.repository.InstanceConfigRepository;
import com.minehub.minecraftmanager.admin.java.application.service.JavaEnvironmentService;
import com.minehub.minecraftmanager.admin.java.infrastructure.persistence.entity.JavaEnvironmentEntity;
import com.minehub.minecraftmanager.admin.java.interfaces.controller.JavaEnvironmentController;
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
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

/**
 * 验证实例与 Java 环境之间的关联
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@SpringBootTest
class InstanceJavaEnvironmentIntegrationTest {

    @Autowired
    private JavaEnvironmentService javaService;

    @Autowired
    private InstanceConfigRepository instanceRepository;

    @Autowired
    private InstanceConfigAssembler assembler;

    /** 创建实例后限制删除被引用的 Java 环境 */
    @Test
    @Transactional
    void associatesAndProtectsJavaEnvironment() throws Exception {
        CoreService coreService = mock(CoreService.class);
        when(coreService.findById(1L)).thenReturn(new CoreInfo(1L, "core", CoreType.PURPUR, "1.21.1", "core/server.jar", null, null, null));
        InstanceConfigService instanceService = new InstanceConfigService(coreService, javaService,
                mock(InstanceCoreFileManager.class), mock(InstanceDirectoryDeletionManager.class), assembler, instanceRepository);
        MockMvc mvc = MockMvcBuilders.standaloneSetup(new InstanceConfigController(instanceService), new JavaEnvironmentController(javaService))
                .setControllerAdvice(new GlobalExceptionHandler()).build();

        JavaEnvironmentEntity javaEnvironment = new JavaEnvironmentEntity();
        javaEnvironment.setJavaVersion("21.0.5");
        javaEnvironment.setExecutablePath("/opt/java/bin/java");
        javaService.create(javaEnvironment);
        String body = "{\"coreId\":\"1\",\"javaEnvironmentId\":\"%s\",\"name\":\"java-link-test\","
                + "\"minMemoryMb\":1024,\"maxMemoryMb\":2048,\"jvmArguments\":[],\"port\":25565,"
                + "\"maxPlayers\":20,\"enableWhitelist\":0,\"onlineMode\":1}";
        assertEquals(404, mvc.perform(post("/api/instances").contentType(MediaType.APPLICATION_JSON)
                .content(body.formatted("999999"))).andReturn().getResponse().getStatus());
        assertEquals(400, mvc.perform(post("/api/instances").contentType(MediaType.APPLICATION_JSON)
                .content(body.formatted("").replace("\"javaEnvironmentId\":\"\",", ""))).andReturn().getResponse().getStatus());
        var created = mvc.perform(post("/api/instances").contentType(MediaType.APPLICATION_JSON)
                .content(body.formatted(javaEnvironment.getId()))).andReturn();
        assertEquals(200, created.getResponse().getStatus());
        String response = created.getResponse().getContentAsString(StandardCharsets.UTF_8);
        assertTrue(response.contains("\"javaEnvironmentId\":\"" + javaEnvironment.getId() + "\""));
        assertTrue(response.contains("\"javaVersion\":\"21.0.5\""));
        Long instanceId = instanceRepository.findAllStandalone().stream()
                .filter(instance -> instance.getName().equals("java-link-test")).findFirst().orElseThrow().getId();
        assertEquals(409, mvc.perform(delete("/api/java-environments/{id}", javaEnvironment.getId())).andReturn().getResponse().getStatus());
        javaEnvironment.setJavaVersion("21.0.6");
        javaService.update(javaEnvironment.getId(), javaEnvironment);
        var detail = mvc.perform(get("/api/instances/{id}", instanceId)).andReturn();
        assertEquals(200, detail.getResponse().getStatus());
        assertTrue(detail.getResponse().getContentAsString(StandardCharsets.UTF_8).contains("\"javaVersion\":\"21.0.6\""));
        assertTrue(mvc.perform(get("/api/instances")).andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8)
                .contains("\"javaVersion\":\"21.0.6\""));
        assertEquals(200, mvc.perform(delete("/api/instances/{id}", instanceId)).andReturn().getResponse().getStatus());
        assertEquals(200, mvc.perform(delete("/api/java-environments/{id}", javaEnvironment.getId())).andReturn().getResponse().getStatus());
    }
}
