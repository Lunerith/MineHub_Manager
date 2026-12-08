package com.minehub.minecraftmanager.admin.java.interfaces.assembler;

import com.minehub.minecraftmanager.admin.java.infrastructure.persistence.entity.JavaEntity;
import com.minehub.minecraftmanager.admin.java.interfaces.dto.JavaSaveDTO;
import com.minehub.minecraftmanager.admin.java.interfaces.vo.JavaVO;
import lombok.experimental.UtilityClass;

/**
 * Java 环境请求和响应数据转换
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@UtilityClass
public class JavaAssembler {

    /**
     * 将 Java 保存请求转换为实体
     *
     * @param dto Java 保存请求
     * @return Java 实体
     */
    public JavaEntity toEntity(JavaSaveDTO dto) {
        return JavaEntity.builder()
            .javaName(dto.javaName())
            .javaVersion(dto.javaVersion())
            .javaPath(dto.javaPath())
            .javaDescription(dto.javaDescription())
            .build();
    }

    /**
     * 将 Java 实体转换为响应数据
     *
     * @param entity Java 实体
     * @return Java 环境详情
     */
    public JavaVO toVO(JavaEntity entity) {
        return JavaVO.builder()
            .id(entity.getId().toString())
            .javaName(entity.getJavaName())
            .javaVersion(entity.getJavaVersion())
            .javaPath(entity.getJavaPath())
            .javaDescription(entity.getJavaDescription())
            .createTime(entity.getCreateTime())
            .updateTime(entity.getUpdateTime())
            .build();
    }
}
