package com.minehub.minecraftmanager.admin.instance.application.service;

import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.minehub.minecraftmanager.admin.common.domain.enums.EnableStatus;
import com.minehub.minecraftmanager.admin.common.domain.enums.ResultCode;
import com.minehub.minecraftmanager.admin.common.domain.exception.BusinessException;
import com.minehub.minecraftmanager.admin.common.infrastructure.constants.MineHubPathConstants;
import com.minehub.minecraftmanager.admin.common.infrastructure.properties.MinehubProperties;
import com.minehub.minecraftmanager.admin.core.application.service.CoreService;
import com.minehub.minecraftmanager.admin.core.infrastructure.persistence.entity.CoreEntity;
import com.minehub.minecraftmanager.admin.instance.domain.enums.InstanceStatus;
import com.minehub.minecraftmanager.admin.instance.infrastructure.persistence.entity.InstanceEntity;
import com.minehub.minecraftmanager.admin.instance.infrastructure.persistence.mapper.InstanceMapper;
import com.minehub.minecraftmanager.admin.instance.interfaces.assembler.InstanceAssembler;
import com.minehub.minecraftmanager.admin.instance.interfaces.dto.InstanceCreateDTO;
import com.minehub.minecraftmanager.admin.instance.interfaces.dto.InstanceUpdateDTO;
import com.minehub.minecraftmanager.admin.instance.interfaces.vo.InstanceVO;
import com.minehub.minecraftmanager.admin.java.application.service.JavaService;
import com.minehub.minecraftmanager.admin.java.infrastructure.persistence.entity.JavaEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.FileSystemUtils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 提供实例管理服务
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Service
@RequiredArgsConstructor
public class InstanceService  extends ServiceImpl<InstanceMapper, InstanceEntity> {

    private final CoreService coreService;                      // 核心模块服务
    private final JavaService javaService;                      // Java 模块服务
    private final MinehubProperties properties;                 // 项目配置
    private final InstanceAssembler instanceAssembler;          // 实例防腐层
    private final InstanceConfigService instanceConfigService;  // 实例配置服务

    /**
     * 根据 ID 查询实例详情
     *
     * @param id 实例 ID
     * @return 实例详情
     */
    public InstanceVO findById(Long id) {
        // 查询实例及其关联的核心和 Java 环境
        InstanceEntity instance = getById(id);
        if (instance == null) throw new BusinessException(ResultCode.NOT_FOUND, "当前实例不存在");
        CoreEntity core = coreService.findById(instance.getInstanceCoreId());
        JavaEntity java = javaService.findById(instance.getInstanceJavaId());
        return instanceAssembler.toVO(instance, core, java);
    }

    /**
     * 查询实例详情列表
     *
     * @return 实例详情列表
     */
    public List<InstanceVO> findAll() {
        // 查询实例列表
        List<InstanceEntity> instances = list();
        if (instances.isEmpty()) return List.of();

        // 批量查询关联的核心和 Java 环境
        Set<Long> coreIds = instances.stream().map(InstanceEntity::getInstanceCoreId).collect(Collectors.toSet());
        Set<Long> javaIds = instances.stream().map(InstanceEntity::getInstanceJavaId).collect(Collectors.toSet());
        Map<Long, CoreEntity> cores = coreService.listByIds(coreIds).stream().collect(Collectors.toMap(CoreEntity::getId, core -> core));
        Map<Long, JavaEntity> javaEnvironments = javaService.listByIds(javaIds).stream().collect(Collectors.toMap(JavaEntity::getId, java -> java));

        // 转换实例详情列表
        return instances.stream().map(instance -> {
            CoreEntity core = cores.get(instance.getInstanceCoreId());
            JavaEntity java = javaEnvironments.get(instance.getInstanceJavaId());
            if (core == null) throw new BusinessException(ResultCode.NOT_FOUND, "当前核心不存在");
            if (java == null) throw new BusinessException(ResultCode.NOT_FOUND, "当前 Java 环境不存在");
            return instanceAssembler.toVO(instance, core, java);
        }).toList();
    }

    /**
     * 创建实例
     *
     * @param dto           创建实例请求
     * @return              是否创建成功
     * @throws IOException  文件创建失败
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean create(InstanceCreateDTO dto) throws IOException {

        // 获取核心和 Java 的详情
        CoreEntity core = coreService.findById(Long.valueOf(dto.coreId()));
        JavaEntity java = javaService.findById(Long.valueOf(dto.javaId()));
        InstanceEntity instance = instanceAssembler.toEntity(dto, core, java);

        // 保存实例并获取自动生成的 ID
        if (!save(instance)) return false;

        // 根据实例 ID 保存相对工作目录
        Path relativeDirectory = Path.of(MineHubPathConstants.INSTANCE_DIRECTORY, instance.getId().toString());
        Path directory = properties.dataRoot().resolve(relativeDirectory);
        instance.setInstanceWorkingDirectory(relativeDirectory.toString());
        if (!updateById(instance)) throw new BusinessException(ResultCode.INTERNAL_ERROR, "保存实例工作目录失败");

        // 创建实例目录并准备核心与配置文件
        Files.createDirectories(directory.getParent());
        Files.createDirectory(directory);

        // 复制核心并生成配置, 失败时清理实例目录
        try {
            Path corePath = properties.dataRoot().resolve(core.getCorePath());
            Files.copy(corePath, directory.resolve(corePath.getFileName()));
            instanceConfigService.createEula(instance);
            instanceConfigService.createServerProperties(instance);
        } catch (IOException | RuntimeException exception) {
            try { FileSystemUtils.deleteRecursively(directory); }
            catch (IOException cleanupException) { exception.addSuppressed(cleanupException); }
            throw exception;
        }
        return true;
    }

    /**
     * 更新实例配置
     *
     * @param id            实例 ID
     * @param dto           实例更新请求
     * @return              是否更新成功
     * @throws IOException  配置文件更新失败
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean update(Long id, InstanceUpdateDTO dto) throws IOException {
        // 查询实例并转换更新字段
        InstanceEntity instance = getById(id);
        if (instance == null) throw new BusinessException(ResultCode.NOT_FOUND, "当前实例不存在");
        instanceAssembler.toEntity(dto, instance);

        // 更新仅保存在实例表中的字段
        boolean updated = lambdaUpdate()
            .eq(InstanceEntity::getId, id)
            .set(InstanceEntity::getInstanceName, instance.getInstanceName())
            .set(InstanceEntity::getInstanceMinMemoryMb, instance.getInstanceMinMemoryMb())
            .set(InstanceEntity::getInstanceMaxMemoryMb, instance.getInstanceMaxMemoryMb())
            .set(InstanceEntity::getInstanceJvmArguments, instance.getInstanceJvmArguments())
            .update();
        if (!updated) return false;

        // 更新配置文件及实例表中对应的配置字段
        Map<String, String> updates = Map.of(
            "server-ip", instance.getInstanceAddress(),
            "server-port", instance.getInstancePort().toString(),
            "max-players", instance.getInstanceMaxPlayers().toString(),
            "difficulty", instance.getInstanceGameDifficulty().getValue(),
            "gamemode", instance.getInstanceGameMode().getValue(),
            "white-list", Boolean.toString(instance.getInstanceWhitelistMode() == EnableStatus.ENABLED),
            "online-mode", Boolean.toString(instance.getInstanceOnlineMode() == EnableStatus.ENABLED)
        );
        instanceConfigService.updateServerProperties(id, updates);
        return true;
    }

    /**
     * 删除实例及其实例目录
     *
     * @param id            实例 ID
     * @return              是否删除成功
     * @throws IOException  实例目录清理失败
     */
    public boolean delete(Long id) throws IOException {
        // 查询实例并检查状态
        InstanceEntity ins = getById(id);
        if (ins == null) throw new BusinessException(ResultCode.NOT_FOUND, "当前实例不存在");
        if (ins.getInstanceStatus() != InstanceStatus.STOPPED) throw new BusinessException(ResultCode.CONFLICT, "当前实例正在运行");

        // 先删除实例记录和实例目录
        if (!removeById(id)) return false;
        Path directory = properties.dataRoot().resolve(MineHubPathConstants.INSTANCE_DIRECTORY).resolve(id.toString());
        try { FileSystemUtils.deleteRecursively(directory); }
        catch (IOException exception) { throw new IOException("实例记录已删除, 但实例目录清理失败", exception); }
        return true;
    }
}
