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
        return InstanceConfig.restore(
                entity.getId(),
                entity.getCoreId(),
                entity.getJavaEnvironmentId(),
                entity.getName(),
                entity.getGameVersion(),
                entity.getCoreType(),
                entity.getCoreName(),
                entity.getMinMemoryMb(),
                entity.getMaxMemoryMb(),
                entity.getJvmArguments(),
                entity.getPort(),
                entity.getMaxPlayers(),
                entity.getEnableWhitelist(),
                entity.getOnlineMode(),
                entity.getCreateTime(),
                entity.getUpdateTime()
        );
    }

    /**
     * 将领域模型转换为持久化实体
     *
     * @param instanceConfig 单例服配置
     */
    public InstanceEntity toEntity(InstanceConfig instanceConfig) {
        InstanceEntity entity = new InstanceEntity();
        entity.setId(instanceConfig.getId());
        entity.setGroupId(null);
        entity.setCoreId(instanceConfig.getCoreId());
        entity.setJavaEnvironmentId(instanceConfig.getJavaEnvironmentId());
        entity.setName(instanceConfig.getName());
        entity.setGameVersion(instanceConfig.getGameVersion());
        entity.setCoreType(instanceConfig.getCoreType());
        entity.setCoreName(instanceConfig.getCoreName());
        entity.setMinMemoryMb(instanceConfig.getMinMemoryMb());
        entity.setMaxMemoryMb(instanceConfig.getMaxMemoryMb());
        entity.setJvmArguments(instanceConfig.getJvmArguments());
        entity.setPort(instanceConfig.getPort());
        entity.setMaxPlayers(instanceConfig.getMaxPlayers());
        entity.setEnableWhitelist(instanceConfig.getEnableWhitelist());
        entity.setOnlineMode(instanceConfig.getOnlineMode());
        entity.setCreateTime(instanceConfig.getCreateTime());
        entity.setUpdateTime(instanceConfig.getUpdateTime());
        return entity;
    }
}
