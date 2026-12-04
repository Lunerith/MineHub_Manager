package com.minehub.minecraftmanager.admin.instance.application.service;

import com.minehub.minecraftmanager.admin.common.infrastructure.properties.MinehubProperties;
import com.minehub.minecraftmanager.admin.common.domain.exception.BusinessException;
import com.minehub.minecraftmanager.admin.common.domain.enums.ResultCode;
import com.minehub.minecraftmanager.admin.common.domain.enums.EnableStatus;
import com.minehub.minecraftmanager.admin.core.domain.enums.CoreType;
import com.minehub.minecraftmanager.admin.instance.domain.model.InstanceConfig;
import com.minehub.minecraftmanager.admin.instance.domain.repository.InstanceConfigRepository;
import com.minehub.minecraftmanager.admin.java.domain.model.JavaEnvironmentInfo;
import com.minehub.minecraftmanager.admin.java.domain.repository.JavaEnvironmentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

/**
 * 验证实例记录删除与工作目录清理的衔接
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@SpringBootTest
class InstanceDeletionIntegrationTest {

    @TempDir
    Path root;

    @Autowired
    private InstanceConfigRepository repository;

    @Autowired
    private JavaEnvironmentRepository javaRepository;

    /** 先删除实例记录再清理目录 */
    @Test
    void deletesConfigurationBeforeDirectory() throws IOException {
        JavaEnvironmentInfo java = javaRepository.insert(JavaEnvironmentInfo.builder()
                .javaVersion("21").executablePath("/opt/java/bin/java").build());
        InstanceConfig created = repository.insert(InstanceConfig.builder()
                .name("delete-test-" + java.id()).coreId(1L).javaEnvironmentId(java.id())
                .gameVersion("1.21").coreType(CoreType.PAPER).coreName("server.jar")
                .minMemoryMb(1024).maxMemoryMb(2048).jvmArguments(List.of()).port(25565).maxPlayers(20)
                .enableWhitelist(EnableStatus.DISABLED).onlineMode(EnableStatus.ENABLED).build());
        InstanceConfig instance = created.toBuilder().workingDirectory("instances/" + created.getId()).build();
        assertTrue(repository.update(instance));
        Path directory = Files.createDirectories(root.resolve("instances").resolve(instance.getId().toString()));
        Files.writeString(directory.resolve("world.dat"), "world");
        var service = new InstanceConfigService(null, new MinehubProperties(root), null, null, null, repository,
                new InstanceLifecycleService(new MinehubProperties(root), new com.minehub.minecraftmanager.admin.instance.application.service.InstanceLogService(), mock(org.springframework.messaging.simp.SimpMessagingTemplate.class), null, mock(org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor.class), repository));

        service.delete(instance.getId());

        assertFalse(repository.findStandaloneById(instance.getId()).isPresent());
        assertFalse(Files.exists(directory));
        javaRepository.deleteById(java.id());
    }

    /** 实例记录不存在时保留同名目录 */
    @Test
    void preservesDirectoryWhenRecordIsMissing() throws IOException {
        Path directory = Files.createDirectories(root.resolve("instances/999"));
        Files.writeString(directory.resolve("world.dat"), "world");
        var service = new InstanceConfigService(null, new MinehubProperties(root), null, null, null, repository,
                new InstanceLifecycleService(new MinehubProperties(root), new com.minehub.minecraftmanager.admin.instance.application.service.InstanceLogService(), mock(org.springframework.messaging.simp.SimpMessagingTemplate.class), null, mock(org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor.class), repository));

        BusinessException error = assertThrows(BusinessException.class, () -> service.delete(999L));

        assertEquals(ResultCode.NOT_FOUND, error.getResultCode());
        assertTrue(Files.exists(directory.resolve("world.dat")));
    }
}
