package com.minehub.minecraftmanager.admin.instance.application.directory;

import com.minehub.minecraftmanager.admin.common.infrastructure.results.ResultCode;
import com.minehub.minecraftmanager.admin.common.application.directory.ApplicationDataDirectory;
import com.minehub.minecraftmanager.admin.common.infrastructure.config.MineHubConfig;
import com.minehub.minecraftmanager.admin.common.domain.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.io.IOException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.UUID;

/**
 * 随实例配置事务删除实例工作目录
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Slf4j
@Component
@RequiredArgsConstructor
public class InstanceDirectoryDeletionManager {

    private final ApplicationDataDirectory dataDirectory;

    /**
     * 暂存实例目录并注册事务完成处理
     *
     * @param id 实例 ID
     */
    public void stageDeletion(Long id) {
        if (!TransactionSynchronizationManager.isSynchronizationActive()) throw new IllegalStateException("删除实例需要事务同步");
        Path relative = Path.of(MineHubConfig.INSTANCE_DIRECTORY, id.toString());
        Path source = dataDirectory.resolve(relative);
        if (Files.notExists(source, LinkOption.NOFOLLOW_LINKS)) return;
        if (!Files.isDirectory(source, LinkOption.NOFOLLOW_LINKS)) throw new BusinessException(ResultCode.CONFLICT, "实例工作目录不可用");

        Path stagedRelative = relative.resolveSibling("." + id + "." + UUID.randomUUID() + ".deleting");
        Path staged = dataDirectory.resolve(stagedRelative);
        try { Files.move(source, staged); }
        catch (IOException exception) { throw new IllegalStateException("暂存待删除实例目录失败", exception); }

        try {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() { deleteStaged(stagedRelative); }

                @Override
                public void afterCompletion(int status) {
                    if (status == STATUS_ROLLED_BACK) restore(stagedRelative, relative);
                    else if (status != STATUS_COMMITTED) log.error("实例删除事务状态未知, 暂存目录需要检查: {}", stagedRelative);
                }
            });
        } catch (RuntimeException exception) {
            restore(stagedRelative, relative);
            throw exception;
        }
    }

    /**
     * 清理已提交的暂存目录且不跟随符号链接
     *
     * @param stagedRelative 暂存目录相对路径
     */
    private void deleteStaged(Path stagedRelative) {
        try {
            Path staged = dataDirectory.resolve(stagedRelative);
            if (!Files.isDirectory(staged, LinkOption.NOFOLLOW_LINKS)) throw new IOException("暂存目录不可用");
            Files.walkFileTree(staged, new SimpleFileVisitor<>() {
                @Override
                public @NonNull FileVisitResult visitFile(@NonNull Path file, @NonNull BasicFileAttributes attributes) throws IOException {
                    Files.delete(file);
                    return FileVisitResult.CONTINUE;
                }

                @Override
                public @NonNull FileVisitResult postVisitDirectory(@NonNull Path directory, @Nullable IOException exception) throws IOException {
                    if (exception != null) throw exception;
                    Files.delete(directory);
                    return FileVisitResult.CONTINUE;
                }
            });
        } catch (IOException | RuntimeException exception) {
            log.error("实例配置已删除, 清理暂存目录失败: {}", stagedRelative, exception);
            throw new BusinessException(ResultCode.INTERNAL_ERROR, "实例配置已删除, 工作目录清理失败, 请检查服务端日志后刷新列表");
        }
    }

    /**
     * 恢复事务回滚的实例目录
     *
     * @param stagedRelative 暂存目录相对路径
     * @param originalRelative 原目录相对路径
     */
    private void restore(Path stagedRelative, Path originalRelative) {
        try { Files.move(dataDirectory.resolve(stagedRelative), dataDirectory.resolve(originalRelative)); }
        catch (IOException | RuntimeException exception) { log.error("恢复实例暂存目录失败: {}", stagedRelative, exception); }
    }
}
