package com.minehub.minecraftmanager.admin.instance.infrastructure.adapter;

import com.minehub.minecraftmanager.admin.instance.domain.model.InstanceConfig;
import com.minehub.minecraftmanager.admin.instance.infrastructure.persistence.entity.InstanceEntity;
import lombok.experimental.UtilityClass;

/**
 * 转换单例服领域模型与持久化实体
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@UtilityClass
public class InstanceConfigPersistenceAdapter {

    /**
     * 将持久化实体转换为领域模型
     *
     * @param entity 持久化实体
     */
    public InstanceConfig toDomain(InstanceEntity entity) {
        return InstanceConfig.builder()
                .id(entity.getId())
                .coreId(entity.getCoreId())
                .javaEnvironmentId(entity.getJavaEnvironmentId())
                .name(entity.getName())
                .gameVersion(entity.getGameVersion())
                .coreType(entity.getCoreType())
                .coreName(entity.getCoreName())
                .workingDirectory(entity.getWorkingDirectory())
                .minMemoryMb(entity.getMinMemoryMb())
                .maxMemoryMb(entity.getMaxMemoryMb())
                .jvmArguments(entity.getJvmArguments())
                .port(entity.getPort())
                .maxPlayers(entity.getMaxPlayers())
                .enableWhitelist(entity.getEnableWhitelist())
                .onlineMode(entity.getOnlineMode())
                .createTime(entity.getCreateTime())
                .updateTime(entity.getUpdateTime())
                .build();
    }

    /**
     * 将领域模型转换为持久化实体
     *
     * @param instanceConfig 单例服配置
     */
    public InstanceEntity toEntity(InstanceConfig instanceConfig) {
        return InstanceEntity.builder()
                .id(instanceConfig.getId())
                .coreId(instanceConfig.getCoreId())
                .javaEnvironmentId(instanceConfig.getJavaEnvironmentId())
                .name(instanceConfig.getName())
                .gameVersion(instanceConfig.getGameVersion())
                .coreType(instanceConfig.getCoreType())
                .coreName(instanceConfig.getCoreName())
                .workingDirectory(instanceConfig.getWorkingDirectory())
                .minMemoryMb(instanceConfig.getMinMemoryMb())
                .maxMemoryMb(instanceConfig.getMaxMemoryMb())
                .jvmArguments(instanceConfig.getJvmArguments())
                .port(instanceConfig.getPort())
                .maxPlayers(instanceConfig.getMaxPlayers())
                .enableWhitelist(instanceConfig.getEnableWhitelist())
                .onlineMode(instanceConfig.getOnlineMode())
                .createTime(instanceConfig.getCreateTime())
                .updateTime(instanceConfig.getUpdateTime())
                .build();
    }
}
