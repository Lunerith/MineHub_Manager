package com.minehub.minecraftmanager.admin.core.interfaces.assembler;

import com.minehub.minecraftmanager.admin.core.domain.enums.CoreType;
import com.minehub.minecraftmanager.admin.core.infrastructure.persistence.entity.CoreEntity;
import com.minehub.minecraftmanager.admin.core.interfaces.dto.CoreSaveDTO;
import com.minehub.minecraftmanager.admin.core.interfaces.vo.CoreVO;
import lombok.experimental.UtilityClass;

/**
 * 核心请求数据转换
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@UtilityClass
public class CoreAssembler {

    /**
     * 将核心保存请求转换为实体类
     *
     * @param dto 核心保存请求
     * @return 核心实体
     */
    public CoreEntity toEntity(CoreSaveDTO dto) {
        return CoreEntity.builder()
            .coreName(dto.coreName())
            .coreType(CoreType.findByCode(dto.coreType()))
            .coreGameVersion(dto.coreGameVersion())
            .coreDescription(dto.coreDescription())
            .build();
    }

    /**
     * 将核心实体转换为响应数据
     *
     * @param entity 核心实体
     * @return 核心详情响应
     */
    public CoreVO toVO(CoreEntity entity) {
        return CoreVO.builder()
            .id(entity.getId().toString())
            .coreName(entity.getCoreName())
            .coreType(entity.getCoreType().getCode())
            .coreCategory(entity.getCoreType().getType())
            .coreGameVersion(entity.getCoreGameVersion())
            .corePath(entity.getCorePath())
            .coreDescription(entity.getCoreDescription())
            .createTime(entity.getCreateTime())
            .updateTime(entity.getUpdateTime())
            .build();
    }
}
