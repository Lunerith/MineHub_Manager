package com.minehub.minecraftmanager.admin.core.application.assembler;

import com.minehub.minecraftmanager.admin.common.infrastructure.results.ResultCode;
import com.minehub.minecraftmanager.admin.common.domain.exception.BusinessException;
import com.minehub.minecraftmanager.admin.core.application.input.CoreInput;
import com.minehub.minecraftmanager.admin.core.domain.model.CoreInfo;
import com.minehub.minecraftmanager.admin.core.domain.enums.CoreType;
import org.springframework.stereotype.Component;

/**
 * 转换核心应用输入与领域模型
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Component
public class CoreAssembler {

    /**
     * 创建或更新核心领域模型
     *
     * @param input 核心信息输入
     * @param existing 已有核心信息, 创建时为空
     * @param filePath 核心文件相对路径
     * @param type 已校验的核心类型
     */
    public CoreInfo toDomain(CoreInput input, CoreInfo existing, String filePath, CoreType type) {
        String description = input.description() == null || input.description().isBlank() ? null : input.description().trim();
        return new CoreInfo(existing == null ? null : existing.id(), input.name().trim(), type, input.gameVersion().trim(),
                filePath, description, existing == null ? null : existing.createTime(), existing == null ? null : existing.updateTime());
    }

    /**
     * 校验核心输入并转换核心类型
     *
     * @param input 核心信息输入
     */
    public CoreType validate(CoreInput input) {
        if (input == null || input.name() == null || input.name().isBlank() || input.name().length() > 100
                || input.gameVersion() == null || input.gameVersion().isBlank() || input.gameVersion().length() > 32
                || input.description() != null && input.description().length() > 500 || input.coreType() == null) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "核心信息无效");
        }
        return CoreType.fromCode(input.coreType()).orElseThrow(() -> new BusinessException(ResultCode.BAD_REQUEST, "核心类型无效"));
    }
}
