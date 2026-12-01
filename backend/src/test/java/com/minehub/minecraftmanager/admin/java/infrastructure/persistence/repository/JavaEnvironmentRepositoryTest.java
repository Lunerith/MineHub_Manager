package com.minehub.minecraftmanager.admin.java.infrastructure.persistence.repository;

import com.minehub.minecraftmanager.admin.java.domain.model.JavaEnvironmentInfo;
import com.minehub.minecraftmanager.admin.java.domain.repository.JavaEnvironmentRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 验证 Java 环境的持久化操作
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@SpringBootTest
class JavaEnvironmentRepositoryTest {

    @Autowired
    private JavaEnvironmentRepository repository;

    /** 验证新增, 查询, 更新和删除 Java 环境 */
    @Test
    @Transactional
    void persistsJavaEnvironment() {
        JavaEnvironmentInfo environment = repository.insert(JavaEnvironmentInfo.builder()
                .javaVersion("21.0.5").executablePath("/opt/java/bin/java").build());
        assertNotNull(environment.id());
        assertNotNull(environment.createTime());
        assertNotNull(environment.updateTime());
        assertTrue(repository.findAll().stream().anyMatch(item -> item.id().equals(environment.id())));
        assertEquals("21.0.5", repository.findById(environment.id()).orElseThrow().javaVersion());

        assertTrue(repository.update(environment.toBuilder().javaVersion("21.0.6").build()));
        assertEquals("21.0.6", repository.findById(environment.id()).orElseThrow().javaVersion());
        assertTrue(repository.deleteById(environment.id()));
        assertTrue(repository.findById(environment.id()).isEmpty());
        assertFalse(repository.deleteById(environment.id()));
    }
}
