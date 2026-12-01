package com.minehub.minecraftmanager.admin.java.application.service;

import com.minehub.minecraftmanager.admin.common.infrastructure.results.ResultCode;
import com.minehub.minecraftmanager.admin.common.domain.exception.BusinessException;
import com.minehub.minecraftmanager.admin.java.domain.model.JavaEnvironmentInfo;
import com.minehub.minecraftmanager.admin.java.interfaces.dto.JavaEnvironmentSaveDTO;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 验证 Java 环境服务的维护流程
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@SpringBootTest
class JavaEnvironmentServiceTest {

    @Autowired
    private JavaEnvironmentService service;

    /** 验证维护流程及不存在的环境处理 */
    @Test
    @Transactional
    void managesJavaEnvironment() {
        JavaEnvironmentSaveDTO input = new JavaEnvironmentSaveDTO();
        input.setJavaVersion("21.0.5");
        input.setExecutablePath("/opt/java/bin/java");
        JavaEnvironmentInfo created = service.create(input);
        assertTrue(service.findAll().stream().anyMatch(item -> item.id().equals(created.id())));
        Instant createTime = service.findById(created.id()).createTime();

        JavaEnvironmentSaveDTO update = new JavaEnvironmentSaveDTO();
        update.setJavaVersion("21.0.6");
        update.setExecutablePath("/opt/java21/bin/java");
        service.update(created.id(), update);
        JavaEnvironmentInfo result = service.findById(created.id());
        assertEquals("21.0.6", result.javaVersion());
        assertEquals("/opt/java21/bin/java", result.executablePath());
        assertEquals(createTime, result.createTime());

        service.delete(created.id());
        assertEquals(ResultCode.NOT_FOUND, assertThrows(BusinessException.class, () -> service.findById(created.id())).getResultCode());
        assertEquals(ResultCode.NOT_FOUND, assertThrows(BusinessException.class, () -> service.update(created.id(), update)).getResultCode());
        assertEquals(ResultCode.NOT_FOUND, assertThrows(BusinessException.class, () -> service.delete(created.id())).getResultCode());
    }
}
