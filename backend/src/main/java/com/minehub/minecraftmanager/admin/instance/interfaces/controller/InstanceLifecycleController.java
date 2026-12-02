package com.minehub.minecraftmanager.admin.instance.interfaces.controller;

import com.minehub.minecraftmanager.admin.common.infrastructure.results.Result;
import com.minehub.minecraftmanager.admin.instance.application.service.InstanceLifecycleService;
import com.minehub.minecraftmanager.admin.instance.interfaces.assembler.InstanceRuntimeInterfaceAssembler;
import com.minehub.minecraftmanager.admin.instance.interfaces.dto.InstanceCommandDTO;
import com.minehub.minecraftmanager.admin.instance.interfaces.vo.InstanceRuntimeVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 提供实例运行控制接口
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/instances/{id}")
public class InstanceLifecycleController {

    private final InstanceLifecycleService instanceLifecycleService;

    /**
     * 查询实例运行信息
     *
     * @param id 实例 ID
     */
    @GetMapping("/runtime")
    public Result<InstanceRuntimeVO> getRuntime(@PathVariable Long id) {
        return Result.success(InstanceRuntimeInterfaceAssembler.toVO(instanceLifecycleService.getRuntime(id)));
    }

    /**
     * 启动实例
     *
     * @param id 实例 ID
     */
    @PostMapping("/start")
    public Result<Void> start(@PathVariable Long id) {
        instanceLifecycleService.start(id);
        return Result.success();
    }

    /**
     * 停止实例
     *
     * @param id 实例 ID
     */
    @PostMapping("/stop")
    public Result<Void> stop(@PathVariable Long id) {
        instanceLifecycleService.stop(id);
        return Result.success();
    }

    /**
     * 重启实例
     *
     * @param id 实例 ID
     */
    @PostMapping("/restart")
    public Result<Void> restart(@PathVariable Long id) {
        instanceLifecycleService.restart(id);
        return Result.success();
    }

    /**
     * 向实例发送命令
     *
     * @param id  实例 ID
     * @param dto 命令请求
     */
    @PostMapping("/commands")
    public Result<Void> sendCommand(@PathVariable Long id, @Valid @RequestBody InstanceCommandDTO dto) {
        instanceLifecycleService.sendCommand(id, dto.getCommand());
        return Result.success();
    }
}
