package com.minehub.minecraftmanager.admin.core.application.service;

import com.minehub.minecraftmanager.admin.common.domain.enums.FileType;
import com.minehub.minecraftmanager.admin.common.infrastructure.results.ResultCode;
import com.minehub.minecraftmanager.admin.common.infrastructure.config.MineHubConfig;
import com.minehub.minecraftmanager.admin.common.application.service.FileUploadService;
import com.minehub.minecraftmanager.admin.common.domain.exception.BusinessException;
import com.minehub.minecraftmanager.admin.core.application.assembler.CoreAssembler;
import com.minehub.minecraftmanager.admin.core.interfaces.dto.CoreSaveDTO;
import com.minehub.minecraftmanager.admin.core.domain.model.CoreInfo;
import com.minehub.minecraftmanager.admin.core.domain.repository.CoreRepository;
import com.minehub.minecraftmanager.admin.core.domain.enums.CoreType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;

/**
 * 编排核心信息和上传文件的管理流程
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Service
@RequiredArgsConstructor
public class CoreService {

    private final CoreAssembler coreAssembler;
    private final CoreRepository coreRepository;
    private final FileUploadService fileUploadService;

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
     * @param dto  核心信息请求
     * @param file 核心文件
     */
    @Transactional
    public CoreInfo create(CoreSaveDTO dto, MultipartFile file) {
        CoreType type = coreAssembler.toCoreType(dto);
        if (file.isEmpty()) throw new BusinessException(ResultCode.BAD_REQUEST, "核心文件不能为空");

        Path path;
        try { path = fileUploadService.save(file, Path.of(MineHubConfig.CORE_DIRECTORY), Set.of(FileType.JAR)); }
        catch (IllegalArgumentException exception) { throw new BusinessException(ResultCode.BAD_REQUEST, exception.getMessage()); }
        catch (FileAlreadyExistsException exception) { throw new BusinessException(ResultCode.CONFLICT, "同名核心文件已存在"); }
        catch (IOException exception) { throw new IllegalStateException("保存核心文件失败", exception); }

        try {
            return coreRepository.insert(coreAssembler.toDomain(dto, null, path.toString(), type));
        } catch (RuntimeException exception) {
            try { fileUploadService.delete(path); }
            catch (IOException cleanupException) { exception.addSuppressed(cleanupException); }
            throw exception;
        }
    }

    /**
     * 更新核心信息
     *
     * @param id  核心 ID
     * @param dto 核心信息请求
     */
    public void update(Long id, CoreSaveDTO dto) {
        CoreInfo existing = findById(id);
        CoreType type = coreAssembler.toCoreType(dto);
        CoreInfo updated = coreAssembler.toDomain(dto, existing, existing.filePath(), type);
        if (!coreRepository.update(updated)) throw new BusinessException(ResultCode.NOT_FOUND, "核心不存在");
    }

    /**
     * 删除核心信息及核心库文件
     *
     * @param id 核心 ID
     */
    @Transactional
    public void delete(Long id) {
        CoreInfo core = findById(id);
        try { fileUploadService.delete(Path.of(core.filePath())); }
        catch (IOException exception) { throw new IllegalStateException("删除核心文件失败", exception); }
        if (!coreRepository.deleteById(id)) throw new BusinessException(ResultCode.NOT_FOUND, "核心不存在");
    }

}
