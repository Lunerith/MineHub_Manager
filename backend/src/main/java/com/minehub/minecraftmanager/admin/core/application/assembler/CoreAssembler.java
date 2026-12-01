package com.minehub.minecraftmanager.admin.core.application.assembler;

import com.minehub.minecraftmanager.admin.core.interfaces.dto.CoreSaveDTO;
import com.minehub.minecraftmanager.admin.core.domain.model.CoreInfo;
import com.minehub.minecraftmanager.admin.core.domain.enums.CoreType;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/**
 * 转换核心请求与领域模型
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Component
public class CoreAssembler {

    /**
     * 创建或更新核心领域模型
     *
     * @param dto      核心信息请求
     * @param existing 已有核心信息, 创建时为空
     * @param filePath 核心文件相对路径
     * @param type     已校验的核心类型
     */
    public CoreInfo toDomain(CoreSaveDTO dto, CoreInfo existing, String filePath, CoreType type) {
        String description = StringUtils.hasText(dto.getDescription()) ? dto.getDescription().trim() : null;
        CoreInfo.CoreInfoBuilder builder = existing == null ? CoreInfo.builder() : existing.toBuilder();
        return builder
                .name(dto.getName().trim())
                .coreType(type)
                .gameVersion(dto.getGameVersion().trim())
                .filePath(filePath)
                .description(description)
                .build();
    }

    /**
     * 转换核心类型
     *
     * @param dto 核心信息请求
     */
    public CoreType toCoreType(CoreSaveDTO dto) {
        return CoreType.findCode(dto.getCoreType());
    }
}
