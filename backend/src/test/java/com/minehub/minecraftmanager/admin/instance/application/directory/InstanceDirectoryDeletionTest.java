package com.minehub.minecraftmanager.admin.instance.application.directory;

import com.minehub.minecraftmanager.admin.common.infrastructure.properties.MinehubProperties;
import com.minehub.minecraftmanager.admin.common.domain.exception.BusinessException;
import com.minehub.minecraftmanager.admin.instance.application.service.InstanceConfigService;
import com.minehub.minecraftmanager.admin.instance.application.service.InstanceLifecycleService;
import com.minehub.minecraftmanager.admin.instance.domain.model.InstanceConfig;
import com.minehub.minecraftmanager.admin.instance.domain.repository.InstanceConfigRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * 验证实例目录删除及路径隔离
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

class InstanceDirectoryDeletionTest {

    @TempDir
    Path root;

    private InstanceConfigRepository repository;
    private InstanceConfigService service;

    /** 准备实例目录 */
    @BeforeEach
    void setUp() throws IOException {
        Files.createDirectories(root.resolve("instances/123/world"));
        Files.writeString(root.resolve("instances/123/world/level.dat"), "world");
        Files.createDirectories(root.resolve("instances/456"));
        Files.writeString(root.resolve("instances/456/keep.txt"), "keep");
        repository = mock(InstanceConfigRepository.class);
        service = new InstanceConfigService(null, new MinehubProperties(root), null, null, null, repository,
            new InstanceLifecycleService(new MinehubProperties(root), new com.minehub.minecraftmanager.admin.instance.application.service.InstanceLogService(), mock(org.springframework.messaging.simp.SimpMessagingTemplate.class), null, mock(org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor.class), repository));
    }

    /** 删除完整目录且不影响其他实例 */
    @Test
    void deletesDirectory() throws IOException {
        prepareInstance(123L);
        when(repository.deleteStandaloneById(123L)).thenAnswer(invocation -> {
            assertTrue(Files.exists(root.resolve("instances/123/world/level.dat")));
            return true;
        });
        service.delete(123L);
        assertFalse(Files.exists(root.resolve("instances/123")));
        try (var files = Files.list(root.resolve("instances"))) { assertEquals(1, files.count()); }
        assertEquals("keep", Files.readString(root.resolve("instances/456/keep.txt")));
    }

    /** 目录缺失时允许继续删除配置 */
    @Test
    void acceptsMissingDirectory() {
        prepareInstance(999L);
        service.delete(999L);
        assertTrue(Files.exists(root.resolve("instances/456/keep.txt")));
    }

    /** 删除符号链接本身而不删除目标目录 */
    @Test
    void doesNotFollowLinks() throws IOException {
        Path outside = Files.createDirectories(root.resolve("outside"));
        Files.writeString(outside.resolve("keep.txt"), "keep");
        try { Files.createSymbolicLink(root.resolve("instances/123/link"), outside); }
        catch (UnsupportedOperationException | IOException | SecurityException exception) { assumeTrue(false, "当前环境无法创建符号链接"); }
        prepareInstance(123L);
        service.delete(123L);
        assertEquals("keep", Files.readString(outside.resolve("keep.txt")));
    }

    /** 目标不是目录时明确返回错误 */
    @Test
    void reportsCleanupFailure() throws IOException {
        Path target = root.resolve("instances/789");
        Files.writeString(target, "not a directory");
        prepareInstance(789L);
        BusinessException error = assertThrows(BusinessException.class, () -> service.delete(789L));
        assertEquals("实例配置已删除, 工作目录不可用", error.getMessage());
        assertTrue(Files.exists(target));
    }

    /**
     * 准备数据库中存在的实例路径
     *
     * @param id 实例 ID
     */
    private void prepareInstance(Long id) {
        InstanceConfig config = mock(InstanceConfig.class);
        when(config.getId()).thenReturn(id);
        when(config.getWorkingDirectory()).thenReturn("instances/" + id);
        when(repository.findStandaloneById(id)).thenReturn(Optional.of(config));
        when(repository.deleteStandaloneById(id)).thenReturn(true);
    }
}
