package com.minehub.minecraftmanager.admin.java.application.assembler;

import com.minehub.minecraftmanager.admin.java.domain.model.JavaEnvironmentInfo;
import com.minehub.minecraftmanager.admin.java.interfaces.dto.JavaEnvironmentSaveDTO;
import org.springframework.stereotype.Component;

/**
 * 转换 Java 环境请求与领域模型
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Component
public class JavaEnvironmentAssembler {

    /**
     * 创建或更新 Java 环境领域模型
     *
     * @param dto      Java 环境保存请求
     * @param existing 已有 Java 环境, 创建时为空
     */
    public JavaEnvironmentInfo toDomain(JavaEnvironmentSaveDTO dto, JavaEnvironmentInfo existing) {
        JavaEnvironmentInfo.JavaEnvironmentInfoBuilder builder = existing == null ? JavaEnvironmentInfo.builder() : existing.toBuilder();
        return builder
                .javaVersion(dto.getJavaVersion())
                .executablePath(dto.getExecutablePath())
                .build();
    }
}
