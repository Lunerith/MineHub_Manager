package com.minehub.minecraftmanager.admin.java.infrastructure.adapter;

import com.minehub.minecraftmanager.admin.java.domain.model.JavaEnvironmentInfo;
import com.minehub.minecraftmanager.admin.java.infrastructure.persistence.entity.JavaEnvironmentEntity;
import lombok.experimental.UtilityClass;

/**
 * 转换 Java 环境领域模型与持久化实体
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@UtilityClass
public class JavaEnvironmentAdapter {

    /**
     * 转换持久化实体
     *
     * @param environment Java 环境信息
     */
    public JavaEnvironmentEntity toEntity(JavaEnvironmentInfo environment) {
        return JavaEnvironmentEntity.builder()
                .id(environment.id())
                .javaVersion(environment.javaVersion())
                .executablePath(environment.executablePath())
                .createTime(environment.createTime())
                .updateTime(environment.updateTime())
                .build();
    }

    /**
     * 转换 Java 环境领域模型
     *
     * @param entity Java 环境持久化实体
     */
    public JavaEnvironmentInfo toDomain(JavaEnvironmentEntity entity) {
        return JavaEnvironmentInfo.builder()
                .id(entity.getId())
                .javaVersion(entity.getJavaVersion())
                .executablePath(entity.getExecutablePath())
                .createTime(entity.getCreateTime())
                .updateTime(entity.getUpdateTime())
                .build();
    }
}
