package com.minehub.minecraftmanager.admin.instance.interfaces.assembler;

import com.minehub.minecraftmanager.admin.instance.domain.enums.InstanceType;
import com.minehub.minecraftmanager.admin.instance.domain.model.InstanceConfig;
import com.minehub.minecraftmanager.admin.instance.domain.model.InstanceRuntimeInfo;
import com.minehub.minecraftmanager.admin.instance.interfaces.vo.InstanceVO;
import lombok.experimental.UtilityClass;

/**
 * 转换实例接口响应
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@UtilityClass
public class InstanceConfigInterfaceAssembler {

    /**
     * 转换实例配置和运行信息
     *
     * @param instanceConfig   实例配置
     * @param javaVersion      Java 版本
     * @param workingDirectory 实例工作目录
     * @param runtime          运行信息
     */
    public InstanceVO toVO(InstanceConfig instanceConfig, String javaVersion, String workingDirectory, InstanceRuntimeInfo runtime) {
        return InstanceVO.builder()
            .id(String.valueOf(instanceConfig.getId()))
            .name(instanceConfig.getName())
            .coreId(instanceConfig.getCoreId().toString())
            .javaEnvironmentId(instanceConfig.getJavaEnvironmentId().toString())
            .javaVersion(javaVersion)
            .type(InstanceType.SINGLE.getCode())
            .gameVersion(instanceConfig.getGameVersion())
            .coreType(instanceConfig.getCoreType().getCode())
            .coreName(instanceConfig.getCoreName())
            .workingDirectory(workingDirectory)
            .minMemoryMb(instanceConfig.getMinMemoryMb())
            .maxMemoryMb(instanceConfig.getMaxMemoryMb())
            .jvmArguments(instanceConfig.getJvmArguments())
            .port(instanceConfig.getPort())
            .maxPlayers(instanceConfig.getMaxPlayers())
            .enableWhitelist(instanceConfig.getEnableWhitelist().getCode())
            .onlineMode(instanceConfig.getOnlineMode().getCode())
            .runStatus(runtime.status().getCode())
            .exitCode(runtime.exitCode())
            .errorMessage(runtime.errorMessage())
            .stopTimedOut(runtime.stopTimedOut())
            .runtimeEpoch(runtime.epoch())
            .runtimeVersion(runtime.version())
            .createTime(instanceConfig.getCreateTime())
            .updateTime(instanceConfig.getUpdateTime())
            .build();
    }
}
