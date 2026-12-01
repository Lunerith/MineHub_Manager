package com.minehub.minecraftmanager.admin.instance.application.assembler;

import com.minehub.minecraftmanager.admin.common.domain.enums.EnableStatus;
import com.minehub.minecraftmanager.admin.core.domain.model.CoreInfo;
import com.minehub.minecraftmanager.admin.instance.domain.model.InstanceConfig;
import com.minehub.minecraftmanager.admin.instance.interfaces.dto.InstanceSaveDTO;
import org.springframework.stereotype.Component;

/**
 * 转换单例服配置请求
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Component
public class InstanceConfigAssembler {

    /**
     * 将请求转换为新建的领域模型
     *
     * @param dto               单例服配置请求
     * @param core              所选核心信息
     * @param javaEnvironmentId Java 环境 ID
     * @param coreFileName      实例目录中的核心文件名
     */
    public InstanceConfig toNewDomain(InstanceSaveDTO dto, CoreInfo core, Long javaEnvironmentId, String coreFileName) {
        return InstanceConfig.builder()
                .name(dto.getName())
                .coreId(core.id())
                .javaEnvironmentId(javaEnvironmentId)
                .gameVersion(core.gameVersion())
                .coreType(core.coreType())
                .coreName(coreFileName)
                .minMemoryMb(dto.getMinMemoryMb())
                .maxMemoryMb(dto.getMaxMemoryMb())
                .jvmArguments(dto.getJvmArguments())
                .port(dto.getPort())
                .maxPlayers(dto.getMaxPlayers())
                .enableWhitelist(EnableStatus.findCode(dto.getEnableWhitelist()))
                .onlineMode(EnableStatus.findCode(dto.getOnlineMode()))
                .build();
    }

    /**
     * 将请求应用到已有领域模型
     *
     * @param instanceConfig 已有单例服配置
     * @param dto            单例服配置请求
     */
    public void updateDomain(InstanceConfig instanceConfig, InstanceSaveDTO dto) {
        instanceConfig.update(
                dto.getName(),
                dto.getMinMemoryMb(),
                dto.getMaxMemoryMb(),
                dto.getJvmArguments(),
                dto.getPort(),
                dto.getMaxPlayers(),
                EnableStatus.findCode(dto.getEnableWhitelist()),
                EnableStatus.findCode(dto.getOnlineMode())
        );
    }

}
