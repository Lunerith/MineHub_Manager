package com.minehub.minecraftmanager.admin.core.interfaces.assembler;

import com.minehub.minecraftmanager.admin.core.application.input.CoreInput;
import com.minehub.minecraftmanager.admin.core.domain.model.CoreInfo;
import com.minehub.minecraftmanager.admin.core.interfaces.dto.CoreSaveDTO;
import com.minehub.minecraftmanager.admin.core.interfaces.vo.CoreVO;
import lombok.experimental.UtilityClass;

/**
 * 转换核心接口请求与响应
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@UtilityClass
public class CoreInterfaceAssembler {

    /**
     * 转换核心应用输入
     *
     * @param dto 核心信息请求
     */
    public CoreInput toInput(CoreSaveDTO dto) {
        return new CoreInput(dto.getName(), dto.getCoreType(), dto.getGameVersion(), dto.getDescription());
    }

    /**
     * 转换核心接口响应
     *
     * @param core 核心信息
     */
    public CoreVO toVO(CoreInfo core) {
        return new CoreVO(core.id().toString(), core.name(), core.coreType().getCode(), core.gameVersion(),
                core.filePath(), core.description(), core.createTime(), core.updateTime());
    }
}
