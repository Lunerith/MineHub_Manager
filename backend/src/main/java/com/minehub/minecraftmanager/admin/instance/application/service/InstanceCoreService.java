package com.minehub.minecraftmanager.admin.instance.application.service;

import com.minehub.minecraftmanager.admin.common.infrastructure.results.ResultCode;
import com.minehub.minecraftmanager.admin.common.domain.exception.BusinessException;
import com.minehub.minecraftmanager.admin.core.domain.model.CoreInfo;
import lombok.extern.slf4j.Slf4j;
import com.minehub.minecraftmanager.admin.common.infrastructure.properties.MinehubProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.FileAlreadyExistsException;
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
@Service
@RequiredArgsConstructor
public class InstanceCoreService {

    private final MinehubProperties properties;

    /**
     * 创建实例目录并复制核心文件
     *
     * @param relativeDirectory 实例工作目录相对路径
     * @param core              所选核心信息
     */
    public void copyToNewInstance(Path relativeDirectory, CoreInfo core) {
        Path source = resolveCoreFile(core);
        Path relativeTarget = relativeDirectory.resolve(source.getFileName());

        createWorkingDirectory(relativeDirectory);
        AtomicBoolean created = new AtomicBoolean(false);
        registerRollbackCleanup(relativeDirectory, relativeTarget, created);
        copyCoreFile(source, relativeTarget, created);
    }

    /**
     * 创建实例工作目录
     *
     * @param relativeDirectory 实例目录相对路径
     */
    private void createWorkingDirectory(Path relativeDirectory) {
        Path directory = properties.dataRoot().resolve(relativeDirectory);
        try {
            Files.createDirectories(directory.getParent());
            Files.createDirectory(directory);
        } catch (FileAlreadyExistsException exception) {
            throw new BusinessException(ResultCode.CONFLICT, "实例工作目录已存在");
        } catch (IOException exception) {
            throw new IllegalStateException("创建实例工作目录失败", exception);
        }
    }

    /**
     * 校验并定位核心库中的文件
     *
     * @param core 所选核心信息
     */
    private Path resolveCoreFile(CoreInfo core) {
        Path sourceRelative = Path.of(core.filePath()).normalize();
        Path source = properties.dataRoot().resolve(sourceRelative);
        if (!Files.isRegularFile(source, LinkOption.NOFOLLOW_LINKS)) {
            throw new BusinessException(ResultCode.CONFLICT, "核心文件不存在或不可用");
        }
        return source;
    }

    /**
     * 注册事务回滚时的实例目录清理
     *
     * @param relativeDirectory 实例目录相对路径
     * @param relativeTarget    核心文件相对路径
     * @param created           是否已创建核心文件
     */
    private void registerRollbackCleanup(Path relativeDirectory, Path relativeTarget, AtomicBoolean created) {
        try {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                /**
                 * 在事务回滚后清理本次创建的实例文件
                 *
                 * @param status 事务完成状态
                 */
                @Override
                public void afterCompletion(int status) { if (status == STATUS_ROLLED_BACK) cleanup(relativeDirectory, relativeTarget, created.get()); }
            });
        } catch (RuntimeException exception) {
            cleanup(relativeDirectory, relativeTarget, false);
            throw exception;
        }
    }

    /**
     * 复制核心文件到实例目录
     *
     * @param source         核心库中的源文件
     * @param relativeTarget 核心文件相对路径
     * @param created        是否已创建核心文件
     */
    private void copyCoreFile(Path source, Path relativeTarget, AtomicBoolean created) {
        try (InputStream input = Files.newInputStream(source, LinkOption.NOFOLLOW_LINKS)) {
            Path target = properties.dataRoot().resolve(relativeTarget);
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
     * @param directory   实例目录相对路径
     * @param target      核心文件相对路径
     * @param fileCreated 是否已创建核心文件
     */
    private void cleanup(Path directory, Path target, boolean fileCreated) {
        try {
            if (fileCreated) Files.deleteIfExists(properties.dataRoot().resolve(target));
            Files.deleteIfExists(properties.dataRoot().resolve(directory));
        } catch (IOException | RuntimeException exception) {
            log.error("清理新建实例目录失败: {}", directory, exception);
        }
    }
}
