package com.minehub.minecraftmanager.admin.instance.application.assembler;

import com.minehub.minecraftmanager.admin.common.domain.enums.EnableStatus;
import com.minehub.minecraftmanager.admin.core.domain.model.CoreInfo;
import com.minehub.minecraftmanager.admin.instance.application.input.InstanceConfigInput;
import com.minehub.minecraftmanager.admin.instance.application.output.InstanceConfigOutput;
import com.minehub.minecraftmanager.admin.instance.application.directory.InstanceDirectoryManager;
import com.minehub.minecraftmanager.admin.instance.domain.enums.InstanceRunStatus;
import com.minehub.minecraftmanager.admin.instance.domain.exception.InstanceConfigValidationException;
import com.minehub.minecraftmanager.admin.instance.domain.model.InstanceConfig;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * 转换单例服配置的应用输入和输出
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Component
@RequiredArgsConstructor
public class InstanceConfigAssembler {

    private final InstanceDirectoryManager instanceDirectoryManager;

    /**
     * 将应用输入转换为新建的领域模型
     *
     * @param input 单例服配置输入
     * @param core 所选核心信息
     * @param javaEnvironmentId Java 环境 ID
     * @param coreFileName 实例目录中的核心文件名
     */
    public InstanceConfig toNewDomain(InstanceConfigInput input, CoreInfo core, Long javaEnvironmentId, String coreFileName) {
        return InstanceConfig.create(
                input.name(),
                core.id(),
                javaEnvironmentId,
                core.gameVersion(),
                core.coreType(),
                coreFileName,
                input.minMemoryMb(),
                input.maxMemoryMb(),
                input.jvmArguments(),
                input.port(),
                input.maxPlayers(),
                EnableStatus.fromCode(input.enableWhitelist()).orElseThrow(() -> new InstanceConfigValidationException("白名单状态编码无效")),
                EnableStatus.fromCode(input.onlineMode()).orElseThrow(() -> new InstanceConfigValidationException("正版验证状态编码无效"))
        );
    }

    /**
     * 将应用输入应用到已有领域模型
     *
     * @param instanceConfig  已有单例服配置
     * @param input           单例服配置输入
     */
    public void updateDomain(InstanceConfig instanceConfig, InstanceConfigInput input) {
        instanceConfig.update(
                input.name(),
                input.minMemoryMb(),
                input.maxMemoryMb(),
                input.jvmArguments(),
                input.port(),
                input.maxPlayers(),
                EnableStatus.fromCode(input.enableWhitelist()).orElseThrow(() -> new InstanceConfigValidationException("白名单状态编码无效")),
                EnableStatus.fromCode(input.onlineMode()).orElseThrow(() -> new InstanceConfigValidationException("正版验证状态编码无效"))
        );
    }

    /**
     * 转换单例服配置为应用层查询结果
     *
     * @param instanceConfig 单例服配置
     * @param javaVersion Java 版本
     */
    public InstanceConfigOutput toOutput(InstanceConfig instanceConfig, String javaVersion) {
        return new InstanceConfigOutput(
                instanceConfig,
                InstanceRunStatus.STOPPED,
                instanceDirectoryManager.workingDirectoryForId(instanceConfig.getId()),
                javaVersion
        );
    }
}
