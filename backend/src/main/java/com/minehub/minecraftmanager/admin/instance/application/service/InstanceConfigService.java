package com.minehub.minecraftmanager.admin.instance.application.service;

import com.minehub.minecraftmanager.admin.instance.application.assembler.InstanceConfigAssembler;
import com.minehub.minecraftmanager.admin.common.infrastructure.config.MineHubConfig;
import com.minehub.minecraftmanager.admin.common.infrastructure.properties.MinehubProperties;
import com.minehub.minecraftmanager.admin.core.application.service.CoreService;
import com.minehub.minecraftmanager.admin.core.domain.model.CoreInfo;
import com.minehub.minecraftmanager.admin.common.domain.exception.BusinessException;
import com.minehub.minecraftmanager.admin.common.domain.enums.ResultCode;
import com.minehub.minecraftmanager.admin.instance.domain.model.InstanceConfig;
import com.minehub.minecraftmanager.admin.instance.application.runtime.InstanceRuntime;
import com.minehub.minecraftmanager.admin.instance.domain.enums.InstanceRunStatus;
import com.minehub.minecraftmanager.admin.instance.infrastructure.config.InstanceProcessConfig;
import com.minehub.minecraftmanager.admin.instance.domain.repository.InstanceConfigRepository;
import com.minehub.minecraftmanager.admin.instance.interfaces.dto.InstanceCreateDTO;
import com.minehub.minecraftmanager.admin.instance.interfaces.dto.InstanceSaveDTO;
import com.minehub.minecraftmanager.admin.instance.interfaces.assembler.InstanceConfigInterfaceAssembler;
import com.minehub.minecraftmanager.admin.instance.interfaces.vo.InstanceVO;
import com.minehub.minecraftmanager.admin.java.application.service.JavaEnvironmentService;
import com.minehub.minecraftmanager.admin.java.domain.model.JavaEnvironmentInfo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.file.Path;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 编排单例服配置的查询和维护流程
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Service
@RequiredArgsConstructor
@Slf4j
public class InstanceConfigService {

    private final CoreService coreService;
    private final MinehubProperties properties;
    private final InstanceCoreService instanceCoreService;
    private final JavaEnvironmentService javaEnvironmentService;
    private final InstanceConfigAssembler instanceConfigAssembler;
    private final InstanceConfigRepository instanceConfigRepository;
    private final InstanceLifecycleService instanceLifecycleService;

    /** 查询全部单例服配置 */
    public List<InstanceVO> findAll() {
        Map<Long, String> versions = javaEnvironmentService
            .findAll()
            .stream()
            .collect(Collectors.toMap(JavaEnvironmentInfo::id, JavaEnvironmentInfo::javaVersion));
        return instanceConfigRepository.findAllStandalone()
            .stream()
            .map(config -> InstanceConfigInterfaceAssembler.toVO(config, versions.get(config.getJavaEnvironmentId()),
                properties.dataRoot().resolve(config.getWorkingDirectory()).toString(), instanceLifecycleService.getRuntime(config)))
            .toList();
    }

    /**
     * 按 ID 查询单例服配置
     *
     * @param id 实例 ID
     */
    public InstanceVO findById(Long id) {
        InstanceConfig instanceConfig = instanceConfigRepository
            .findStandaloneById(id)
            .orElseThrow(() -> new BusinessException(ResultCode.NOT_FOUND, "单例服配置不存在"));
        String javaVersion = javaEnvironmentService.findById(instanceConfig.getJavaEnvironmentId()).javaVersion();
        return InstanceConfigInterfaceAssembler.toVO(instanceConfig, javaVersion,
                properties.dataRoot().resolve(instanceConfig.getWorkingDirectory()).toString(), instanceLifecycleService.getRuntime(instanceConfig));
    }

    /**
     * 创建单例服配置
     *
     * @param dto 单例服配置请求
     */
    @Transactional
    public InstanceVO create(InstanceCreateDTO dto) {
        CoreInfo core = coreService.findById(Long.valueOf(dto.getCoreId()));
        Long javaEnvironmentId = Long.valueOf(dto.getJavaEnvironmentId());
        JavaEnvironmentInfo javaEnvironment = javaEnvironmentService.findById(javaEnvironmentId);
        String coreFileName = Path.of(core.filePath()).getFileName().toString();
        InstanceConfig instanceConfig = instanceConfigRepository.insert(instanceConfigAssembler.toNewDomain(dto, core, javaEnvironmentId, coreFileName));
        String workingDirectory = MineHubConfig.INSTANCE_DIRECTORY + "/" + instanceConfig.getId();
        instanceConfig = instanceConfig.toBuilder().workingDirectory(workingDirectory).build();
        if (!instanceConfigRepository.update(instanceConfig)) throw new BusinessException(ResultCode.NOT_FOUND, "单例服配置不存在");
        instanceConfig = instanceConfigRepository
            .findStandaloneById(instanceConfig.getId())
            .orElseThrow(() -> new BusinessException(ResultCode.NOT_FOUND, "单例服配置不存在"));
        instanceCoreService.copyToNewInstance(Path.of(instanceConfig.getWorkingDirectory()), core);
        return InstanceConfigInterfaceAssembler.toVO(
            instanceConfig,
            javaEnvironment.javaVersion(),
            properties.dataRoot().resolve(instanceConfig.getWorkingDirectory()).toString(),
            instanceLifecycleService.getRuntime(instanceConfig)
        );
    }

    /**
     * 更新单例服配置
     *
     * @param id  实例 ID
     * @param dto 单例服配置请求
     */
    public void update(Long id, InstanceSaveDTO dto) {
        InstanceConfig instanceConfig = instanceConfigRepository
            .findStandaloneById(id)
            .orElseThrow(() -> new BusinessException(ResultCode.NOT_FOUND, "单例服配置不存在"));
        instanceConfigAssembler.updateDomain(instanceConfig, dto);
        if (!instanceConfigRepository.update(instanceConfig)) throw new BusinessException(ResultCode.NOT_FOUND, "单例服配置不存在");
    }

    /**
     * 删除单例服配置及工作目录
     *
     * @param id 实例 ID
     */
    public void delete(Long id) {
        InstanceConfig existing = instanceConfigRepository.findStandaloneById(id)
            .orElseThrow(() -> new BusinessException(ResultCode.NOT_FOUND, "单例服配置不存在"));
        InstanceRuntime runtime = instanceLifecycleService.runtimeFor(existing);
        synchronized (runtime) {
            InstanceRunStatus status = runtime.getStatus();
            if (status == InstanceRunStatus.STARTING || status == InstanceRunStatus.RUNNING || status == InstanceRunStatus.STOPPING) {
                throw new BusinessException(ResultCode.CONFLICT, "实例正在启动或运行, 无法删除");
            }
            InstanceConfig instanceConfig = instanceConfigRepository
                .findStandaloneById(id)
                .orElseThrow(() -> new BusinessException(ResultCode.NOT_FOUND, "单例服配置不存在"));
            Path relativeDirectory = Path.of(instanceConfig.getWorkingDirectory());
            Path directory = properties.dataRoot().resolve(relativeDirectory);
            if (!Files.notExists(directory.resolve(InstanceProcessConfig.RUNNING_MARKER_FILE))) {
                throw new BusinessException(ResultCode.CONFLICT, "实例存在运行标记, 请确认原服务端进程已退出后恢复");
            }
            if (!instanceConfigRepository.deleteStandaloneById(id)) throw new BusinessException(ResultCode.NOT_FOUND, "单例服配置不存在");
            runtime.setDeleted(true);
            instanceLifecycleService.removeLogs(id);
            if (Files.notExists(directory, LinkOption.NOFOLLOW_LINKS)) return;
            if (!Files.isDirectory(directory, LinkOption.NOFOLLOW_LINKS)) throw new BusinessException(ResultCode.CONFLICT, "实例配置已删除, 工作目录不可用");
            try {
                Files.walkFileTree(directory, new SimpleFileVisitor<>() {
                    /**
                     * 删除实例目录中的文件
                     *
                     * @param file       当前文件
                     * @param attributes 文件属性
                     */
                    @Override
                    public @NonNull FileVisitResult visitFile(@NonNull Path file, @NonNull BasicFileAttributes attributes) throws IOException {
                        Files.delete(file);
                        return FileVisitResult.CONTINUE;
                    }

                    /**
                     * 删除遍历完成的实例目录
                     *
                     * @param directory 当前目录
                     * @param exception 遍历异常
                     */
                    @Override
                    public @NonNull FileVisitResult postVisitDirectory(@NonNull Path directory, @Nullable IOException exception) throws IOException {
                        if (exception != null) throw exception;
                        Files.delete(directory);
                        return FileVisitResult.CONTINUE;
                    }
                });
            } catch (IOException | RuntimeException exception) {
                log.error("清理实例工作目录失败: {}", relativeDirectory, exception);
                throw new BusinessException(ResultCode.INTERNAL_ERROR, "实例配置已删除, 工作目录清理失败, 请检查服务端日志后刷新列表");
            }
        }
    }
}
