package com.minehub.minecraftmanager.admin.core.application.directory;

import com.minehub.minecraftmanager.admin.common.Infrastructure.properties.MinehubProperties;
import com.minehub.minecraftmanager.admin.common.application.directory.ApplicationDataDirectory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 验证核心库文件的事务删除
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

class CoreFileDeletionManagerTest {

    @TempDir
    Path root;

    private CoreFileDeletionManager manager;

    /** 准备核心文件与事务同步 */
    @BeforeEach
    void setUp() throws IOException {
        Files.createDirectories(root.resolve("core"));
        Files.write(root.resolve("core/test.jar"), new byte[]{1, 2, 3});
        manager = new CoreFileDeletionManager(new ApplicationDataDirectory(new MinehubProperties(root)));
        TransactionSynchronizationManager.initSynchronization();
    }

    /** 清理事务同步状态 */
    @AfterEach
    void tearDown() {
        if (TransactionSynchronizationManager.isSynchronizationActive()) TransactionSynchronizationManager.clearSynchronization();
    }

    /** 提交时删除核心库中的原文件 */
    @Test
    void deletesOriginalOnCommit() throws IOException {
        manager.stageDeletion("core/test.jar");
        complete(TransactionSynchronization.STATUS_COMMITTED);
        try (var files = Files.list(root.resolve("core"))) {
            assertFalse(files.findAny().isPresent());
        }
    }

    /** 回滚时恢复核心库中的原文件 */
    @Test
    void restoresOriginalOnRollback() {
        manager.stageDeletion("core/test.jar");
        complete(TransactionSynchronization.STATUS_ROLLED_BACK);
        assertTrue(Files.exists(root.resolve("core/test.jar")));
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
