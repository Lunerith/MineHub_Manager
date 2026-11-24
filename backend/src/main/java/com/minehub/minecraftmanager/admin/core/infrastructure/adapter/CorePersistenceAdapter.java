package com.minehub.minecraftmanager.admin.core.infrastructure.adapter;

import com.minehub.minecraftmanager.admin.core.domain.model.CoreInfo;
import com.minehub.minecraftmanager.admin.core.infrastructure.persistence.entity.CoreEntity;
import lombok.experimental.UtilityClass;

/**
 * 转换核心领域模型与持久化实体
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@UtilityClass
public class CorePersistenceAdapter {

    /**
     * 转换持久化实体
     *
     * @param core 核心信息
     */
    public CoreEntity toEntity(CoreInfo core) {
        CoreEntity entity = new CoreEntity();
        entity.setId(core.id());
        entity.setName(core.name());
        entity.setCoreType(core.coreType());
        entity.setGameVersion(core.gameVersion());
        entity.setFilePath(core.filePath());
        entity.setDescription(core.description());
        entity.setCreateTime(core.createTime());
        entity.setUpdateTime(core.updateTime());
        return entity;
    }

    /**
     * 转换核心领域模型
     *
     * @param entity 核心持久化实体
     */
    public CoreInfo toDomain(CoreEntity entity) {
        return new CoreInfo(
            entity.getId(),
            entity.getName(),
            entity.getCoreType(),
            entity.getGameVersion(),
            entity.getFilePath(),
            entity.getDescription(),
            entity.getCreateTime(),
            entity.getUpdateTime()
        );
    }
}
