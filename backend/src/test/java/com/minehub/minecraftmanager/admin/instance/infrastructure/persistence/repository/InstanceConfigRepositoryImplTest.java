package com.minehub.minecraftmanager.admin.instance.infrastructure.persistence.repository;

import com.minehub.minecraftmanager.admin.common.domain.enums.EnableStatus;
import com.minehub.minecraftmanager.admin.core.domain.enums.CoreType;
import com.minehub.minecraftmanager.admin.instance.domain.model.InstanceConfig;
import com.minehub.minecraftmanager.admin.instance.domain.repository.InstanceConfigRepository;
import com.minehub.minecraftmanager.admin.java.domain.model.JavaEnvironmentInfo;
import com.minehub.minecraftmanager.admin.java.domain.repository.JavaEnvironmentRepository;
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
        JavaEnvironmentInfo javaEnvironment = javaEnvironmentRepository.insert(JavaEnvironmentInfo.builder()
                .javaVersion("21").executablePath("/opt/java/bin/java").build());
        InstanceConfig created = repository.insert(InstanceConfig.builder()
                .name("timestamp-test").coreId(1L).javaEnvironmentId(javaEnvironment.id())
                .gameVersion("1.21.1").coreType(CoreType.PURPUR).coreName("server.jar")
                .minMemoryMb(1024).maxMemoryMb(2048).jvmArguments(List.of()).port(25565).maxPlayers(20)
                .enableWhitelist(EnableStatus.DISABLED).onlineMode(EnableStatus.ENABLED).build());
        Instant originalUpdateTime = created.getUpdateTime();
        created.update("timestamp-test-updated", 1024, 2048, List.of(), 25565, 20, EnableStatus.DISABLED, EnableStatus.ENABLED);

        assertTrue(repository.update(created));
        InstanceConfig updated = repository.findStandaloneById(created.getId()).orElseThrow();
        assertTrue(updated.getUpdateTime().isAfter(originalUpdateTime));
    }
}
