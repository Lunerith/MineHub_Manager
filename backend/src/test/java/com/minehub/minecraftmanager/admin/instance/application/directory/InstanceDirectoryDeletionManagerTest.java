package com.minehub.minecraftmanager.admin.instance.application.directory;

import com.minehub.minecraftmanager.admin.common.infrastructure.properties.MinehubProperties;
import com.minehub.minecraftmanager.admin.common.application.directory.ApplicationDataDirectory;
import com.minehub.minecraftmanager.admin.common.domain.exception.BusinessException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * 验证实例目录的事务删除及路径隔离
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

class InstanceDirectoryDeletionManagerTest {

    @TempDir
    Path root;

    private InstanceDirectoryDeletionManager manager;

    /** 准备实例目录和事务同步 */
    @BeforeEach
    void setUp() throws IOException {
        Files.createDirectories(root.resolve("instances/123/world"));
        Files.writeString(root.resolve("instances/123/world/level.dat"), "world");
        Files.createDirectories(root.resolve("instances/456"));
        Files.writeString(root.resolve("instances/456/keep.txt"), "keep");
        manager = new InstanceDirectoryDeletionManager(new ApplicationDataDirectory(new MinehubProperties(root)));
        TransactionSynchronizationManager.initSynchronization();
    }

    /** 清理事务同步状态 */
    @AfterEach
    void tearDown() {
        if (TransactionSynchronizationManager.isSynchronizationActive()) TransactionSynchronizationManager.clearSynchronization();
    }

    /** 提交后删除完整目录且不影响其他实例 */
    @Test
    void deletesDirectoryAfterCommit() throws IOException {
        manager.stageDeletion(123L);
        assertFalse(Files.exists(root.resolve("instances/123")));
        TransactionSynchronizationManager.getSynchronizations().forEach(TransactionSynchronization::afterCommit);
        complete(TransactionSynchronization.STATUS_COMMITTED);
        try (var files = Files.list(root.resolve("instances"))) { assertEquals(1, files.count()); }
        assertEquals("keep", Files.readString(root.resolve("instances/456/keep.txt")));
    }

    /** 事务回滚后恢复完整目录 */
    @Test
    void restoresDirectoryOnRollback() throws IOException {
        manager.stageDeletion(123L);
        complete(TransactionSynchronization.STATUS_ROLLED_BACK);
        assertEquals("world", Files.readString(root.resolve("instances/123/world/level.dat")));
    }

    /** 目录缺失时允许继续删除配置 */
    @Test
    void acceptsMissingDirectory() {
        manager.stageDeletion(999L);
        assertTrue(TransactionSynchronizationManager.getSynchronizations().isEmpty());
    }

    /** 缺少事务时保留原目录 */
    @Test
    void rejectsMissingSynchronization() {
        TransactionSynchronizationManager.clearSynchronization();
        assertThrows(IllegalStateException.class, () -> manager.stageDeletion(123L));
        assertTrue(Files.exists(root.resolve("instances/123/world/level.dat")));
    }

    /** 删除符号链接本身而不删除目标目录 */
    @Test
    void doesNotFollowLinks() throws IOException {
        Path outside = Files.createDirectories(root.resolve("outside"));
        Files.writeString(outside.resolve("keep.txt"), "keep");
        try { Files.createSymbolicLink(root.resolve("instances/123/link"), outside); }
        catch (UnsupportedOperationException | IOException | SecurityException exception) { assumeTrue(false, "当前环境无法创建符号链接"); }
        manager.stageDeletion(123L);
        TransactionSynchronizationManager.getSynchronizations().forEach(TransactionSynchronization::afterCommit);
        complete(TransactionSynchronization.STATUS_COMMITTED);
        assertEquals("keep", Files.readString(outside.resolve("keep.txt")));
    }

    /** 提交后清理失败时明确返回错误并保留暂存路径 */
    @Test
    void reportsCleanupFailure() throws IOException {
        manager.stageDeletion(123L);
        Path staged;
        try (var files = Files.list(root.resolve("instances"))) {
            staged = files.filter(path -> path.getFileName().toString().endsWith(".deleting")).findFirst().orElseThrow();
        }
        Files.move(staged, staged.resolveSibling("moved"));
        Files.writeString(staged, "not a directory");
        BusinessException error = assertThrows(BusinessException.class,
                () -> TransactionSynchronizationManager.getSynchronizations().forEach(TransactionSynchronization::afterCommit));
        assertTrue(error.getMessage().contains("实例配置已删除"));
        assertTrue(Files.exists(staged));
    }

    /**
     * 模拟事务结束
     *
     * @param status 事务完成状态
     */
    private void complete(int status) {
        TransactionSynchronizationManager.getSynchronizations().forEach(callback -> callback.afterCompletion(status));
    }
}
