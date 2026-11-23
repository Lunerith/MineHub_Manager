package com.minehub.minecraftmanager.admin.core.application.service;

import com.minehub.minecraftmanager.admin.common.Infrastructure.enums.FileType;
import com.minehub.minecraftmanager.admin.common.Infrastructure.results.ResultCode;
import com.minehub.minecraftmanager.admin.common.application.directory.ApplicationDirectories;
import com.minehub.minecraftmanager.admin.common.application.storage.FileStorageService;
import com.minehub.minecraftmanager.admin.common.domain.exception.BusinessException;
import com.minehub.minecraftmanager.admin.core.application.input.CoreInput;
import com.minehub.minecraftmanager.admin.core.application.assembler.CoreAssembler;
import com.minehub.minecraftmanager.admin.core.application.directory.CoreFileDeletionManager;
import com.minehub.minecraftmanager.admin.core.domain.model.CoreInfo;
import com.minehub.minecraftmanager.admin.core.domain.repository.CoreRepository;
import com.minehub.minecraftmanager.admin.core.domain.enums.CoreType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;

/**
 * 编排核心信息和上传文件的管理流程
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Slf4j
@Service
@RequiredArgsConstructor
public class CoreService {

    private final CoreRepository coreRepository;
    private final FileStorageService fileStorageService;
    private final CoreAssembler coreAssembler;
    private final CoreFileDeletionManager coreFileDeletionManager;

    /** 查询全部核心信息 */
    public List<CoreInfo> findAll() {
        return coreRepository.findAll();
    }

    /**
     * 按 ID 查询核心信息
     *
     * @param id 核心 ID
     */
    public CoreInfo findById(Long id) {
        return coreRepository.findById(id).orElseThrow(() -> new BusinessException(ResultCode.NOT_FOUND, "核心不存在"));
    }

    /**
     * 上传文件并创建核心信息
     *
     * @param input 核心信息输入
     * @param file 核心文件
     */
    @Transactional
    public CoreInfo create(CoreInput input, MultipartFile file) {
        CoreType type = coreAssembler.validate(input);
        if (file.isEmpty()) throw new BusinessException(ResultCode.BAD_REQUEST, "核心文件不能为空");

        Path path;
        try {
            path = fileStorageService.save(file, ApplicationDirectories.CORE, Set.of(FileType.JAR));
        } catch (IllegalArgumentException exception) {
            throw new BusinessException(ResultCode.BAD_REQUEST, exception.getMessage());
        } catch (IOException exception) {
            throw new IllegalStateException("保存核心文件失败", exception);
        }

        try {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                /**
                 * 事务未提交时清理本次上传的文件
                 *
                 * @param status 事务完成状态
                 */
                @Override
                public void afterCompletion(int status) {
                    if (status == STATUS_ROLLED_BACK) cleanup(path);
                }
            });
        } catch (RuntimeException exception) {
            cleanup(path);
            throw exception;
        }

        return coreRepository.insert(coreAssembler.toDomain(input, null, path.toString(), type));
    }

    /**
     * 更新核心信息
     *
     * @param id 核心 ID
     * @param input 核心信息输入
     */
    public void update(Long id, CoreInput input) {
        CoreInfo existing = findById(id);
        CoreType type = coreAssembler.validate(input);
        CoreInfo updated = coreAssembler.toDomain(input, existing, existing.filePath(), type);
        if (!coreRepository.update(updated)) throw new BusinessException(ResultCode.NOT_FOUND, "核心不存在");
    }

    /**
     * 删除核心信息及核心库文件
     *
     * @param id 核心 ID
     */
    @Transactional
    public void delete(Long id) {
        CoreInfo core = coreRepository.findByIdForUpdate(id).orElseThrow(() -> new BusinessException(ResultCode.NOT_FOUND, "核心不存在"));
        coreFileDeletionManager.stageDeletion(core.filePath());
        if (!coreRepository.deleteById(id)) throw new BusinessException(ResultCode.NOT_FOUND, "核心不存在");
    }

    /**
     * 清理本次上传的核心文件
     *
     * @param path 核心文件相对路径
     */
    private void cleanup(Path path) {
        try {
            fileStorageService.delete(path);
        } catch (IOException | RuntimeException exception) {
            log.error("清理上传的核心文件失败: {}", path, exception);
        }
    }
}
