package com.minehub.minecraftmanager.admin.java.infrastructure.persistence.repository;

import com.minehub.minecraftmanager.admin.java.infrastructure.persistence.entity.JavaEnvironmentEntity;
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
        JavaEnvironmentEntity entity = new JavaEnvironmentEntity();
        entity.setJavaVersion("21.0.5");
        entity.setExecutablePath("/opt/java/bin/java");

        repository.insert(entity);
        assertNotNull(entity.getId());
        assertNotNull(entity.getCreateTime());
        assertNotNull(entity.getUpdateTime());
        assertTrue(repository.findAll().stream().anyMatch(item -> item.getId().equals(entity.getId())));
        assertEquals("21.0.5", repository.findById(entity.getId()).orElseThrow().getJavaVersion());

        entity.setJavaVersion("21.0.6");
        assertTrue(repository.update(entity));
        assertEquals("21.0.6", repository.findById(entity.getId()).orElseThrow().getJavaVersion());
        assertTrue(repository.deleteById(entity.getId()));
        assertTrue(repository.findById(entity.getId()).isEmpty());
        assertFalse(repository.deleteById(entity.getId()));
    }
}
