package com.minehub.minecraftmanager.admin.core.application.service;

import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.minehub.minecraftmanager.admin.common.application.service.NetworkService;
import com.minehub.minecraftmanager.admin.common.domain.enums.FileType;
import com.minehub.minecraftmanager.admin.common.domain.enums.ResultCode;
import com.minehub.minecraftmanager.admin.common.domain.exception.BusinessException;
import com.minehub.minecraftmanager.admin.common.infrastructure.constants.MineHubPathConstants;
import com.minehub.minecraftmanager.admin.common.infrastructure.properties.MinehubProperties;
import com.minehub.minecraftmanager.admin.core.infrastructure.persistence.entity.CoreEntity;
import com.minehub.minecraftmanager.admin.core.infrastructure.persistence.mapper.CoreMapper;
import com.minehub.minecraftmanager.admin.core.interfaces.assembler.CoreAssembler;
import com.minehub.minecraftmanager.admin.core.interfaces.dto.CoreSaveDTO;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;

/**
 * 定义核心基础服务
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Service
@RequiredArgsConstructor
public class CoreService extends ServiceImpl<CoreMapper, CoreEntity> {

    private final MinehubProperties properties;     // 项目配置
    private final NetworkService networkService;    // 网络服务

    /**
     * 根据 ID 查询核心详情
     *
     * @param id    核心 ID
     * @return      核心详情
     */

    public CoreEntity findById(Long id) {
        CoreEntity entity = this.getById(id);
        if (entity == null) throw new BusinessException(ResultCode.NOT_FOUND, "当前核心不存在");
        return entity;
    }

    /**
     * 查询核心详情列表
     *
     * @return  核心详情列表
     */
    public List<CoreEntity> findAll() {
        return list();
    }

    /**
     * 新增核心数据
     *
     * @param file      核心文件
     * @param dto       核心详情字段
     * @return          布尔值
     */
    public boolean create(@NonNull MultipartFile file, @NonNull CoreSaveDTO dto) throws IOException {
        // 上传核心文件并转换 path 变量为 String 类型
        CoreEntity entity = CoreAssembler.toEntity(dto);
        Path path = networkService.upload(file, Path.of(MineHubPathConstants.CORE_DIRECTORY), Set.of(FileType.JAR));
        entity.setCorePath(path.toString());

        // 处理核心异常处理
        boolean saved;
        try { saved = save(entity); }
        catch (RuntimeException e) {
            try { Files.deleteIfExists(properties.dataRoot().resolve(path)); }
            catch (IOException e1) { e.addSuppressed(e1); }
            throw e;
        }
        if (!saved) Files.deleteIfExists(properties.dataRoot().resolve(path));

        // 返回结果
        return saved;
    }

    /**
     * 更新核心详情
     *
     * @param id    核心 ID
     * @return      布尔值
     */
    public boolean update(@NonNull Long id, @NonNull CoreSaveDTO dto) {
        // 转换 DTO -> Entity
        CoreEntity entity = CoreAssembler.toEntity(dto);
        entity.setId(id);
        return updateById(entity);
    }

    /**
     * 删除核心
     *
     * @param id    核心 ID
     * @return      布尔值
     */
    public boolean delete(@NonNull Long id) throws IOException {
        CoreEntity entity = findById(id);
        boolean removed = removeById(id);
        if (removed) Files.deleteIfExists(properties.dataRoot().resolve(entity.getCorePath()));
        return removed;
    }

    /**
     * 下载核心
     *
     * @param id            核心 ID
     * @return              核心文件
     * @throws IOException  错误异常
     */
    public Resource download(@NonNull Long id) throws IOException {
        CoreEntity entity = findById(id);
        return networkService.download(Path.of(entity.getCorePath()));
    }

}
