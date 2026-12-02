package com.minehub.minecraftmanager.admin.instance.interfaces.assembler;

import com.minehub.minecraftmanager.admin.instance.domain.model.InstanceRuntimeInfo;
import com.minehub.minecraftmanager.admin.instance.domain.enums.InstanceType;
import com.minehub.minecraftmanager.admin.instance.domain.model.InstanceConfig;
import com.minehub.minecraftmanager.admin.instance.interfaces.vo.InstanceDetailVO;
import com.minehub.minecraftmanager.admin.instance.interfaces.vo.InstanceListVO;
import lombok.experimental.UtilityClass;

/**
 * 转换单例服接口响应
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@UtilityClass
public class InstanceConfigInterfaceAssembler {

    /**
     * 将实例配置转换为列表响应
     *
     * @param instanceConfig 单例服配置
     * @param javaVersion    Java 版本
     * @param runtime        运行信息
     */
    public InstanceListVO toListVO(InstanceConfig instanceConfig, String javaVersion, InstanceRuntimeInfo runtime) {
        return InstanceListVO.builder()
                .id(String.valueOf(instanceConfig.getId()))
                .name(instanceConfig.getName())
                .coreId(instanceConfig.getCoreId().toString())
                .javaEnvironmentId(instanceConfig.getJavaEnvironmentId().toString())
                .javaVersion(javaVersion)
                .type(InstanceType.SINGLE.getCode())
                .gameVersion(instanceConfig.getGameVersion())
                .coreType(instanceConfig.getCoreType().getCode())
                .minMemoryMb(instanceConfig.getMinMemoryMb())
                .maxMemoryMb(instanceConfig.getMaxMemoryMb())
                .port(instanceConfig.getPort())
                .maxPlayers(instanceConfig.getMaxPlayers())
                .runStatus(runtime.status().getCode())
                .runtimeEpoch(runtime.epoch())
                .runtimeVersion(runtime.version())
                .build();
    }

    /**
     * 将实例配置转换为详情响应
     *
     * @param instanceConfig   单例服配置
     * @param javaVersion      Java 版本
     * @param workingDirectory 实例工作目录
     * @param runtime          运行信息
     */
    public InstanceDetailVO toDetailVO(InstanceConfig instanceConfig, String javaVersion, String workingDirectory, InstanceRuntimeInfo runtime) {
        return InstanceDetailVO.builder()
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
                .runtimeEpoch(runtime.epoch())
                .runtimeVersion(runtime.version())
                .createTime(instanceConfig.getCreateTime())
                .updateTime(instanceConfig.getUpdateTime())
                .build();
    }
}
