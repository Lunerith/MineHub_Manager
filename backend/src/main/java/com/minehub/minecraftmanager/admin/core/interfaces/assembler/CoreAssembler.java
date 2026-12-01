package com.minehub.minecraftmanager.admin.core.interfaces.assembler;

import com.minehub.minecraftmanager.admin.core.domain.model.CoreInfo;
import com.minehub.minecraftmanager.admin.core.interfaces.vo.CoreVO;
import lombok.experimental.UtilityClass;

/**
 * 转换核心接口请求与响应
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@UtilityClass
public class CoreAssembler {

    /**
     * 转换核心接口响应
     *
     * @param core 核心信息
     */
    public CoreVO toVO(CoreInfo core) {
        return CoreVO.builder()
                .id(core.id().toString())
                .name(core.name())
                .coreType(core.coreType().getCode())
                .gameVersion(core.gameVersion())
                .filePath(core.filePath())
                .description(core.description())
                .createTime(core.createTime())
                .updateTime(core.updateTime())
                .build();
    }
}
