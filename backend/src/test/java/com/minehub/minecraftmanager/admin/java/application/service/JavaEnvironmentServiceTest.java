package com.minehub.minecraftmanager.admin.java.application.service;

import com.minehub.minecraftmanager.admin.common.Infrastructure.results.ResultCode;
import com.minehub.minecraftmanager.admin.common.domain.exception.BusinessException;
import com.minehub.minecraftmanager.admin.java.infrastructure.persistence.entity.JavaEnvironmentEntity;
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
        JavaEnvironmentEntity input = new JavaEnvironmentEntity();
        input.setJavaVersion("21.0.5");
        input.setExecutablePath("/opt/java/bin/java");
        JavaEnvironmentEntity created = service.create(input);
        assertTrue(service.findAll().stream().anyMatch(item -> item.getId().equals(created.getId())));
        Instant createTime = service.findById(created.getId()).getCreateTime();

        JavaEnvironmentEntity update = new JavaEnvironmentEntity();
        update.setJavaVersion("21.0.6");
        update.setExecutablePath("/opt/java21/bin/java");
        service.update(created.getId(), update);
        JavaEnvironmentEntity result = service.findById(created.getId());
        assertEquals("21.0.6", result.getJavaVersion());
        assertEquals("/opt/java21/bin/java", result.getExecutablePath());
        assertEquals(createTime, result.getCreateTime());

        service.delete(created.getId());
        assertEquals(ResultCode.NOT_FOUND, assertThrows(BusinessException.class, () -> service.findById(created.getId())).getResultCode());
        assertEquals(ResultCode.NOT_FOUND, assertThrows(BusinessException.class, () -> service.update(created.getId(), update)).getResultCode());
        assertEquals(ResultCode.NOT_FOUND, assertThrows(BusinessException.class, () -> service.delete(created.getId())).getResultCode());
    }
}
