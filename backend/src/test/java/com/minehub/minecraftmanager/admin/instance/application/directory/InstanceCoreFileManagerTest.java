package com.minehub.minecraftmanager.admin.instance.application.directory;

import com.minehub.minecraftmanager.admin.common.infrastructure.properties.MinehubProperties;
import com.minehub.minecraftmanager.admin.common.domain.exception.BusinessException;
import com.minehub.minecraftmanager.admin.core.domain.model.CoreInfo;
import com.minehub.minecraftmanager.admin.core.domain.enums.CoreType;
import com.minehub.minecraftmanager.admin.common.infrastructure.results.ResultCode;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 验证实例核心文件复制与回滚清理
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

class InstanceCoreFileManagerTest {

    @TempDir
    Path root;

    private InstanceCoreFileManager manager;
    private CoreInfo core;

    /** 准备核心文件与事务同步 */
    @BeforeEach
    void setUp() throws IOException {
        Files.createDirectories(root.resolve("core"));
        Files.write(root.resolve("core/test.jar"), new byte[]{1, 2, 3});
        manager = new InstanceCoreFileManager(new MinehubProperties(root));
        core = new CoreInfo(1L, "test", CoreType.PURPUR, "1.21.1", "core/test.jar", null, null, null);
        TransactionSynchronizationManager.initSynchronization();
    }

    /** 清理事务同步状态 */
    @AfterEach
    void tearDown() {
        if (TransactionSynchronizationManager.isSynchronizationActive()) TransactionSynchronizationManager.clearSynchronization();
    }

    /** 提交时保留复制后的核心文件 */
    @Test
    void copiesCoreOnCommit() throws IOException {
        manager.copyToNewInstance(Path.of("instances", "123"), core);
        complete(TransactionSynchronization.STATUS_COMMITTED);
        assertArrayEquals(new byte[]{1, 2, 3}, Files.readAllBytes(root.resolve("instances/123/test.jar")));
    }

    /** 回滚时仅清理本次创建的文件和空目录 */
    @Test
    void cleansNewDirectoryOnRollback() {
        manager.copyToNewInstance(Path.of("instances", "123"), core);
        complete(TransactionSynchronization.STATUS_ROLLED_BACK);
        assertFalse(Files.exists(root.resolve("instances/123")));
        assertTrue(Files.exists(root.resolve("core/test.jar")));
    }

    /** 注册事务同步失败时清理新建的空目录 */
    @Test
    void cleansDirectoryWhenSynchronizationIsUnavailable() {
        TransactionSynchronizationManager.clearSynchronization();
        assertThrows(IllegalStateException.class, () -> manager.copyToNewInstance(Path.of("instances", "123"), core));
        assertFalse(Files.exists(root.resolve("instances/123")));
        assertTrue(Files.exists(root.resolve("core/test.jar")));
    }

    /** 已有实例目录冲突时保留原有数据 */
    @Test
    void preservesExistingDirectory() throws IOException {
        Path existing = Files.createDirectories(root.resolve("instances/123"));
        Files.writeString(existing.resolve("keep.txt"), "keep");
        BusinessException error = assertThrows(BusinessException.class, () -> manager.copyToNewInstance(Path.of("instances", "123"), core));
        assertEquals(ResultCode.CONFLICT, error.getResultCode());
        complete(TransactionSynchronization.STATUS_ROLLED_BACK);
        assertTrue(Files.exists(existing.resolve("keep.txt")));
    }

    /** 核心文件缺失时不创建实例目录 */
    @Test
    void rejectsMissingCore() throws IOException {
        Files.delete(root.resolve("core/test.jar"));
        assertThrows(BusinessException.class, () -> manager.copyToNewInstance(Path.of("instances", "123"), core));
        assertFalse(Files.exists(root.resolve("instances/123")));
    }

    /**
     * 模拟事务完成回调
     *
     * @param status 事务完成状态
     */
    private void complete(int status) {
        TransactionSynchronizationManager.getSynchronizations().forEach(callback -> callback.afterCompletion(status));
    }
}
