package com.minehub.minecraftmanager.admin.instance.interfaces.controller;

import com.minehub.minecraftmanager.admin.common.interfaces.vo.Result;
import com.minehub.minecraftmanager.admin.instance.application.service.InstanceProcessService;
import com.minehub.minecraftmanager.admin.instance.interfaces.dto.InstanceCommandDTO;
import com.minehub.minecraftmanager.admin.instance.interfaces.vo.InstanceLogSnapshotVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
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
public class InstanceProcessController {

    private final InstanceProcessService instanceProcessService;

    /**
     * 启动实例
     *
     * @param id 实例 ID
     */
    @PostMapping("/start")
    public Result<Void> start(@PathVariable Long id) {
        instanceProcessService.start(id);
        return Result.success();
    }

    /**
     * 停止实例
     *
     * @param id 实例 ID
     */
    @PostMapping("/stop")
    public Result<Void> stop(@PathVariable Long id) {
        instanceProcessService.stop(id);
        return Result.success();
    }

    /**
     * 重启实例
     *
     * @param id 实例 ID
     */
    @PostMapping("/restart")
    public Result<Void> restart(@PathVariable Long id) {
        instanceProcessService.restart(id);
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
        instanceProcessService.sendCommand(id, dto.getCommand());
        return Result.success();
    }

    /**
     * 读取实例日志
     *
     * @param id         实例 ID
     * @param generation 缓存标识
     * @param after      上次读取的序号
     */
    @GetMapping("/logs")
    public Result<InstanceLogSnapshotVO> readLogs(
        @PathVariable Long id,
        @RequestParam(required = false) String generation,
        @RequestParam(required = false) Long after) {
        return Result.success(instanceProcessService.readLogs(id, generation, after));
    }
}
