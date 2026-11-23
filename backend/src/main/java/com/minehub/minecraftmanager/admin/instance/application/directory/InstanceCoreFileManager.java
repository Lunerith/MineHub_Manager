package com.minehub.minecraftmanager.admin.instance.application.directory;

import com.minehub.minecraftmanager.admin.common.Infrastructure.results.ResultCode;
import com.minehub.minecraftmanager.admin.common.application.directory.ApplicationDataDirectory;
import com.minehub.minecraftmanager.admin.common.application.directory.ApplicationDirectories;
import com.minehub.minecraftmanager.admin.common.domain.exception.BusinessException;
import com.minehub.minecraftmanager.admin.core.domain.model.CoreInfo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * 将所选核心复制到新建实例的工作目录
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Slf4j
@Component
@RequiredArgsConstructor
public class InstanceCoreFileManager {

    public static final String CORE_FILE_NAME = "server.jar";

    private final ApplicationDataDirectory dataDirectory;
    private final InstanceDirectoryManager instanceDirectoryManager;

    /**
     * 创建实例目录并复制核心文件
     *
     * @param id 实例 ID
     * @param core 所选核心信息
     */
    public void copyToNewInstance(Long id, CoreInfo core) {
        Path sourceRelative = Path.of(core.filePath()).normalize();
        if (sourceRelative.isAbsolute() || !sourceRelative.startsWith(ApplicationDirectories.CORE)
                || sourceRelative.equals(ApplicationDirectories.CORE)) {
            throw new BusinessException(ResultCode.CONFLICT, "核心文件路径无效");
        }
        Path source = dataDirectory.resolve(sourceRelative);
        if (!Files.isRegularFile(source, LinkOption.NOFOLLOW_LINKS)) {
            throw new BusinessException(ResultCode.CONFLICT, "核心文件不存在或不可用");
        }

        instanceDirectoryManager.createWorkingDirectory(id);
        Path relativeDirectory = ApplicationDirectories.INSTANCES.resolve(id.toString());
        Path relativeTarget = relativeDirectory.resolve(CORE_FILE_NAME);
        AtomicBoolean created = new AtomicBoolean(false);
        try {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                /**
                 * 事务回滚时清理本次创建的文件及空目录
                 *
                 * @param status 事务完成状态
                 */
                @Override
                public void afterCompletion(int status) {
                    if (status == STATUS_ROLLED_BACK) cleanup(relativeDirectory, relativeTarget, created.get());
                }
            });
        } catch (RuntimeException exception) {
            cleanup(relativeDirectory, relativeTarget, false);
            throw exception;
        }

        try (InputStream input = Files.newInputStream(source, LinkOption.NOFOLLOW_LINKS)) {
            Path target = dataDirectory.resolve(relativeTarget);
            try (OutputStream output = Files.newOutputStream(target, StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE, LinkOption.NOFOLLOW_LINKS)) {
                created.set(true);
                input.transferTo(output);
            }
        } catch (IOException exception) {
            throw new IllegalStateException("复制核心文件失败", exception);
        }
    }

    /**
     * 删除本次创建的核心文件和空工作目录
     *
     * @param directory 实例目录相对路径
     * @param target 核心文件相对路径
     * @param fileCreated 是否已创建核心文件
     */
    private void cleanup(Path directory, Path target, boolean fileCreated) {
        try {
            if (fileCreated) Files.deleteIfExists(dataDirectory.resolve(target));
            Files.deleteIfExists(dataDirectory.resolve(directory));
        } catch (IOException | RuntimeException exception) {
            log.error("清理新建实例目录失败: {}", directory, exception);
        }
    }
}
