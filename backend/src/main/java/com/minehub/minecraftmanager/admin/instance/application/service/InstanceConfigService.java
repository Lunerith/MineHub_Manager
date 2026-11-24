package com.minehub.minecraftmanager.admin.instance.application.service;

import com.minehub.minecraftmanager.admin.instance.application.assembler.InstanceConfigAssembler;
import com.minehub.minecraftmanager.admin.instance.application.input.InstanceConfigInput;
import com.minehub.minecraftmanager.admin.instance.application.output.InstanceConfigOutput;
import com.minehub.minecraftmanager.admin.instance.application.directory.InstanceCoreFileManager;
import com.minehub.minecraftmanager.admin.core.application.service.CoreService;
import com.minehub.minecraftmanager.admin.core.domain.model.CoreInfo;
import com.minehub.minecraftmanager.admin.instance.domain.exception.InstanceConfigNotFoundException;
import com.minehub.minecraftmanager.admin.instance.domain.model.InstanceConfig;
import com.minehub.minecraftmanager.admin.instance.domain.repository.InstanceConfigRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.file.Path;
import java.util.List;

/**
 * 编排单例服配置的查询和维护流程
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Service
@RequiredArgsConstructor
public class InstanceConfigService {

    private final InstanceCoreFileManager instanceCoreFileManager;
    private final CoreService coreService;
    private final InstanceConfigAssembler instanceConfigAssembler;
    private final InstanceConfigRepository instanceConfigRepository;

    /** 查询全部单例服配置 */
    public List<InstanceConfigOutput> findAll() {
        return instanceConfigRepository.findAllStandalone().stream().map(instanceConfigAssembler::toOutput).toList();
    }

    /**
     * 按 ID 查询单例服配置
     *
     * @param id 实例 ID
     */
    public InstanceConfigOutput findById(Long id) {
        InstanceConfig instanceConfig = instanceConfigRepository.findStandaloneById(id).orElseThrow(InstanceConfigNotFoundException::new);
        return instanceConfigAssembler.toOutput(instanceConfig);
    }

    /**
     * 创建单例服配置
     *
     * @param input 单例服配置输入
     * @param coreId 所选核心 ID
     */
    @Transactional
    public InstanceConfigOutput create(InstanceConfigInput input, Long coreId) {
        CoreInfo core = coreService.findById(coreId);
        String coreFileName = Path.of(core.filePath()).getFileName().toString();
        InstanceConfig instanceConfig = instanceConfigRepository.insert(instanceConfigAssembler.toNewDomain(input, core, coreFileName));
        InstanceConfigOutput output = instanceConfigAssembler.toOutput(instanceConfig);
        instanceCoreFileManager.copyToNewInstance(instanceConfig.getId(), core);
        return output;
    }

    /**
     * 更新单例服配置
     *
     * @param id    实例 ID
     * @param input 单例服配置输入
     */
    public void update(Long id, InstanceConfigInput input) {
        InstanceConfig instanceConfig = instanceConfigRepository.findStandaloneById(id).orElseThrow(InstanceConfigNotFoundException::new);
        instanceConfigAssembler.updateDomain(instanceConfig, input);
        if (!instanceConfigRepository.update(instanceConfig)) throw new InstanceConfigNotFoundException();
    }

    /**
     * 删除单例服配置
     *
     * @param id 实例 ID
     */
    public void delete(Long id) {
        if (!instanceConfigRepository.deleteStandaloneById(id)) throw new InstanceConfigNotFoundException();
    }
}
