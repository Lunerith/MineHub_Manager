package com.minehub.minecraftmanager.admin.core.application.directory;

import com.minehub.minecraftmanager.admin.common.Infrastructure.results.ResultCode;
import com.minehub.minecraftmanager.admin.common.application.directory.ApplicationDataDirectory;
import com.minehub.minecraftmanager.admin.common.application.directory.ApplicationDirectories;
import com.minehub.minecraftmanager.admin.common.domain.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.UUID;

/**
 * 随核心记录事务删除核心库中的文件
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Slf4j
@Component
@RequiredArgsConstructor
public class CoreFileDeletionManager {

    private final ApplicationDataDirectory dataDirectory;

    /**
     * 暂存核心文件并注册事务完成处理
     *
     * @param filePath 核心文件相对路径
     */
    public void stageDeletion(String filePath) {
        Path relativePath = Path.of(filePath).normalize();
        if (relativePath.isAbsolute() || !relativePath.startsWith(ApplicationDirectories.CORE)
                || relativePath.equals(ApplicationDirectories.CORE)) {
            throw new BusinessException(ResultCode.CONFLICT, "核心文件路径无效");
        }
        Path source = dataDirectory.resolve(relativePath);
        if (Files.notExists(source, LinkOption.NOFOLLOW_LINKS)) return;
        if (!Files.isRegularFile(source, LinkOption.NOFOLLOW_LINKS)) {
            throw new BusinessException(ResultCode.CONFLICT, "核心文件不可用");
        }
        Path stagedRelative = relativePath.resolveSibling("." + UUID.randomUUID() + ".deleting");
        Path staged = dataDirectory.resolve(stagedRelative);
        try {
            Files.move(source, staged);
        } catch (IOException exception) {
            throw new IllegalStateException("暂存待删除核心文件失败", exception);
        }

        try {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                /**
                 * 事务提交后删除暂存文件, 回滚后恢复文件
                 *
                 * @param status 事务完成状态
                 */
                @Override
                public void afterCompletion(int status) {
                    if (status == STATUS_COMMITTED) deleteStaged(stagedRelative);
                    else if (status == STATUS_ROLLED_BACK) restore(stagedRelative, relativePath);
                    else log.error("核心删除事务状态未知, 暂存文件需要检查: {}", stagedRelative);
                }
            });
        } catch (RuntimeException exception) {
            restore(stagedRelative, relativePath);
            throw exception;
        }
    }

    /**
     * 删除已提交的暂存文件
     *
     * @param stagedRelative 暂存文件相对路径
     */
    private void deleteStaged(Path stagedRelative) {
        try {
            Files.deleteIfExists(dataDirectory.resolve(stagedRelative));
        } catch (IOException | RuntimeException exception) {
            log.error("删除核心暂存文件失败: {}", stagedRelative, exception);
        }
    }

    /**
     * 恢复事务回滚的核心文件
     *
     * @param stagedRelative 暂存文件相对路径
     * @param originalRelative 原文件相对路径
     */
    private void restore(Path stagedRelative, Path originalRelative) {
        try {
            Files.move(dataDirectory.resolve(stagedRelative), dataDirectory.resolve(originalRelative));
        } catch (IOException | RuntimeException exception) {
            log.error("恢复核心暂存文件失败: {}", stagedRelative, exception);
        }
    }
}
