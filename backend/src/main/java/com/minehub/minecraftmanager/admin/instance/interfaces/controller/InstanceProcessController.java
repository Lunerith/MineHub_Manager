package com.minehub.minecraftmanager.admin.instance.interfaces.controller;

import com.minehub.minecraftmanager.admin.common.interfaces.vo.Result;
import com.minehub.minecraftmanager.admin.instance.application.service.InstanceProcessService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;

/**
 * 提供实例进程管理接口
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/instances/{id}")
public class InstanceProcessController {

    private final InstanceProcessService instanceProcessService;  // 实例进程服务

    /**
     * 启动实例
     *
     * @param id            实例 ID
     * @return              操作结果
     * @throws IOException  进程启动失败
     */
    @PostMapping("/start")
    public Result<Void> start(@PathVariable("id") Long id) throws IOException {
        instanceProcessService.start(id);
        return Result.success();
    }

    /**
     * 停止实例
     *
     * @param id            实例 ID
     * @return              操作结果
     * @throws IOException  发送停止命令失败
     */
    @PostMapping("/stop")
    public Result<Void> stop(@PathVariable("id") Long id) throws IOException {
        instanceProcessService.stop(id);
        return Result.success();
    }

    /**
     * 重启实例
     *
     * @param id                     实例 ID
     * @return                       操作结果
     * @throws IOException           进程停止或启动失败
     * @throws InterruptedException  等待进程退出时被中断
     */
    @PostMapping("/restart")
    public Result<Void> restart(@PathVariable("id") Long id) throws IOException, InterruptedException {
        instanceProcessService.restart(id);
        return Result.success();
    }
}
