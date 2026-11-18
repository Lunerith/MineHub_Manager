package com.minehub.minecraftmanager.keeper.instance.infrastructure.handler;

import com.minehub.minecraftmanager.common.process.ProcessSpec;
import com.minehub.minecraftmanager.keeper.instance.application.InstanceProcessService;
import com.minehub.minecraftmanager.keeper.instance.infrastructure.converter.InstanceStartDTOConverter;
import com.minehub.minecraftmanager.keeper.instance.infrastructure.dto.InstanceStartDTO;
import java.io.IOException;
import org.springframework.stereotype.Component;

/**
 * 处理来自 Admin 的实例启动参数
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Component
public class InstanceStartHandler {

    private final InstanceStartDTOConverter converter;
    private final InstanceProcessService processService;

    /**
     * 创建实例启动处理器
     *
     * @param converter 实例启动参数转换器
     * @param processService 实例进程服务
     */
    public InstanceStartHandler(InstanceStartDTOConverter converter, InstanceProcessService processService) {
        this.converter = converter;
        this.processService = processService;
    }

    /**
     * 校验并启动指定实例
     *
     * @param instanceId 实例 ID
     * @param dto 实例启动参数
     * @throws IOException 参数路径无效或启动失败
     */
    public void start(String instanceId, InstanceStartDTO dto) throws IOException {
        ProcessSpec spec = converter.convert(dto);
        processService.start(instanceId, spec);
    }
}
