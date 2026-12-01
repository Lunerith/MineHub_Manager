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
public class CoreAdapter {

    /**
     * 转换持久化实体
     *
     * @param core 核心信息
     */
    public CoreEntity toEntity(CoreInfo core) {
        return CoreEntity.builder()
                .id(core.id())
                .name(core.name())
                .coreType(core.coreType())
                .gameVersion(core.gameVersion())
                .filePath(core.filePath())
                .description(core.description())
                .createTime(core.createTime())
                .updateTime(core.updateTime())
                .build();
    }

    /**
     * 转换核心领域模型
     *
     * @param entity 核心持久化实体
     */
    public CoreInfo toDomain(CoreEntity entity) {
        return CoreInfo.builder()
                .id(entity.getId())
                .name(entity.getName())
                .coreType(entity.getCoreType())
                .gameVersion(entity.getGameVersion())
                .filePath(entity.getFilePath())
                .description(entity.getDescription())
                .createTime(entity.getCreateTime())
                .updateTime(entity.getUpdateTime())
                .build();
    }
}
