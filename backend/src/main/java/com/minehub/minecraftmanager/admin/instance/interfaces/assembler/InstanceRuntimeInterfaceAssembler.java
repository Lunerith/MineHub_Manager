package com.minehub.minecraftmanager.admin.instance.interfaces.assembler;

import com.minehub.minecraftmanager.admin.instance.domain.model.InstanceRuntimeInfo;
import com.minehub.minecraftmanager.admin.instance.interfaces.vo.InstanceRuntimeVO;
import com.minehub.minecraftmanager.admin.instance.interfaces.vo.InstanceStatusEventVO;
import lombok.experimental.UtilityClass;

/**
 * 转换实例运行信息响应
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@UtilityClass
public class InstanceRuntimeInterfaceAssembler {

    /**
     * 转换运行信息响应
     *
     * @param runtime 实例运行信息
     */
    public InstanceRuntimeVO toVO(InstanceRuntimeInfo runtime) {
        return InstanceRuntimeVO.builder()
            .runStatus(runtime.status().getCode())
            .exitCode(runtime.exitCode())
            .errorMessage(runtime.errorMessage())
            .stopTimedOut(runtime.stopTimedOut())
            .epoch(runtime.epoch())
            .version(runtime.version())
            .build();
    }

    /**
     * 转换运行信息变更事件
     *
     * @param instanceId 实例 ID
     * @param runtime    实例运行信息
     */
    public InstanceStatusEventVO toStatusEvent(Long instanceId, InstanceRuntimeInfo runtime) {
        return InstanceStatusEventVO.builder()
            .instanceId(instanceId.toString())
            .runStatus(runtime.status().getCode())
            .exitCode(runtime.exitCode())
            .errorMessage(runtime.errorMessage())
            .stopTimedOut(runtime.stopTimedOut())
            .epoch(runtime.epoch())
            .version(runtime.version())
            .build();
    }
}
