package com.minehub.minecraftmanager.admin.instance.application.service;

import com.minehub.minecraftmanager.admin.common.Infrastructure.properties.MinehubProperties;
import com.minehub.minecraftmanager.admin.common.application.directory.ApplicationDataDirectory;
import com.minehub.minecraftmanager.admin.common.domain.enums.EnableStatus;
import com.minehub.minecraftmanager.admin.core.domain.enums.CoreType;
import com.minehub.minecraftmanager.admin.instance.application.directory.InstanceDirectoryDeletionManager;
import com.minehub.minecraftmanager.admin.instance.domain.model.InstanceConfig;
import com.minehub.minecraftmanager.admin.instance.domain.repository.InstanceConfigRepository;
import com.minehub.minecraftmanager.admin.java.infrastructure.persistence.entity.JavaEnvironmentEntity;
import com.minehub.minecraftmanager.admin.java.infrastructure.persistence.repository.JavaEnvironmentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 验证实例删除事务与工作目录清理的衔接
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

    @Autowired
    private PlatformTransactionManager transactionManager;

    /** 提交删除后同时移除配置与目录 */
    @Test
    void commitsConfigurationAndDirectoryDeletion() throws IOException {
        verifyDeletion(false);
    }

    /** 事务回滚后同时保留配置与目录 */
    @Test
    void restoresConfigurationAndDirectoryOnRollback() throws IOException {
        verifyDeletion(true);
    }

    /**
     * 使用真实数据库事务验证删除结果
     *
     * @param rollback 是否回滚删除事务
     */
    private void verifyDeletion(boolean rollback) throws IOException {
        JavaEnvironmentEntity java = new JavaEnvironmentEntity();
        java.setJavaVersion("21");
        java.setExecutablePath("/opt/java/bin/java");
        javaRepository.insert(java);
        InstanceConfig instance = repository.insert(InstanceConfig.create(
                "delete-test-" + java.getId(), 1L, java.getId(), "1.21", CoreType.PAPER, "server.jar",
                1024, 2048, List.of(), 25565, 20, EnableStatus.DISABLED, EnableStatus.ENABLED));
        Path directory = Files.createDirectories(root.resolve("instances").resolve(instance.getId().toString()));
        Files.writeString(directory.resolve("world.dat"), "world");
        var deletion = new InstanceDirectoryDeletionManager(new ApplicationDataDirectory(new MinehubProperties(root)));
        var service = new InstanceConfigService(null, null, null, deletion, null, repository);

        new TransactionTemplate(transactionManager).executeWithoutResult(status -> {
            service.delete(instance.getId());
            if (rollback) status.setRollbackOnly();
        });

        if (rollback) {
            assertTrue(repository.findStandaloneById(instance.getId()).isPresent());
            assertTrue(Files.exists(directory.resolve("world.dat")));
            repository.deleteStandaloneById(instance.getId());
        } else {
            assertFalse(repository.findStandaloneById(instance.getId()).isPresent());
            assertFalse(Files.exists(directory));
        }
        javaRepository.deleteById(java.getId());
    }
}
