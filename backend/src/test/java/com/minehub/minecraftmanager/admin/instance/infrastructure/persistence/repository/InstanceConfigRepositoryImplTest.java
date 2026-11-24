package com.minehub.minecraftmanager.admin.instance.infrastructure.persistence.repository;

import com.minehub.minecraftmanager.admin.common.domain.enums.EnableStatus;
import com.minehub.minecraftmanager.admin.core.domain.enums.CoreType;
import com.minehub.minecraftmanager.admin.instance.domain.model.InstanceConfig;
import com.minehub.minecraftmanager.admin.instance.domain.repository.InstanceConfigRepository;
import com.minehub.minecraftmanager.admin.java.infrastructure.persistence.entity.JavaEnvironmentEntity;
import com.minehub.minecraftmanager.admin.java.infrastructure.persistence.repository.JavaEnvironmentRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 验证单例服配置更新时刷新更新时间
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@SpringBootTest
class InstanceConfigRepositoryImplTest {

    @Autowired
    private InstanceConfigRepository repository;

    @Autowired
    private JavaEnvironmentRepository javaEnvironmentRepository;

    /** 更新配置后重新读取最新更新时间 */
    @Test
    @Transactional
    void refreshesUpdateTime() {
        JavaEnvironmentEntity javaEnvironment = new JavaEnvironmentEntity();
        javaEnvironment.setJavaVersion("21");
        javaEnvironment.setExecutablePath("/opt/java/bin/java");
        javaEnvironmentRepository.insert(javaEnvironment);
        InstanceConfig created = repository.insert(InstanceConfig.create(
                "timestamp-test", 1L, javaEnvironment.getId(), "1.21.1", CoreType.PURPUR, "server.jar",
                1024, 2048, List.of(), 25565, 20, EnableStatus.DISABLED, EnableStatus.ENABLED
        ));
        Instant originalUpdateTime = created.getUpdateTime();
        created.update("timestamp-test-updated", 1024, 2048, List.of(), 25565, 20, EnableStatus.DISABLED, EnableStatus.ENABLED);

        assertTrue(repository.update(created));
        InstanceConfig updated = repository.findStandaloneById(created.getId()).orElseThrow();
        assertTrue(updated.getUpdateTime().isAfter(originalUpdateTime));
    }
}
