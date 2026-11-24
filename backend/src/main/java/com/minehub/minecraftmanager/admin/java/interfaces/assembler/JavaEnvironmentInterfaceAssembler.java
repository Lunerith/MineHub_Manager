package com.minehub.minecraftmanager.admin.java.interfaces.assembler;

import com.minehub.minecraftmanager.admin.java.infrastructure.persistence.entity.JavaEnvironmentEntity;
import com.minehub.minecraftmanager.admin.java.interfaces.dto.JavaEnvironmentSaveDTO;
import com.minehub.minecraftmanager.admin.java.interfaces.vo.JavaEnvironmentVO;
import lombok.experimental.UtilityClass;

/**
 * 转换 Java 环境接口请求, 持久化实体和响应
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@UtilityClass
public class JavaEnvironmentInterfaceAssembler {

    /**
     * 将创建请求转换为持久化实体
     *
     * @param dto Java 环境保存请求
     */
    public JavaEnvironmentEntity toEntity(JavaEnvironmentSaveDTO dto) {
        JavaEnvironmentEntity entity = new JavaEnvironmentEntity();
        updateEntity(dto, entity);
        return entity;
    }

    /**
     * 使用完整更新请求修改持久化实体
     *
     * @param dto    Java 环境保存请求
     * @param entity 待更新的持久化实体
     */
    public void updateEntity(JavaEnvironmentSaveDTO dto, JavaEnvironmentEntity entity) {
        entity.setJavaVersion(dto.getJavaVersion());
        entity.setExecutablePath(dto.getExecutablePath());
    }

    /**
     * 将持久化实体转换为响应
     *
     * @param entity Java 环境持久化实体
     */
    public JavaEnvironmentVO toVO(JavaEnvironmentEntity entity) {
        JavaEnvironmentVO vo = new JavaEnvironmentVO();
        vo.setId(entity.getId().toString());
        vo.setJavaVersion(entity.getJavaVersion());
        vo.setExecutablePath(entity.getExecutablePath());
        vo.setCreateTime(entity.getCreateTime());
        vo.setUpdateTime(entity.getUpdateTime());
        return vo;
    }
}
