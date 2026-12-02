package com.minehub.minecraftmanager.admin.instance.application.runtime;

import com.minehub.minecraftmanager.admin.instance.domain.enums.InstanceRunStatus;
import com.minehub.minecraftmanager.admin.instance.domain.model.InstanceRuntimeInfo;
import com.minehub.minecraftmanager.admin.instance.infrastructure.process.MinecraftServerProcess;
import lombok.Getter;
import lombok.Setter;

import java.util.concurrent.CompletableFuture;

/**
 * 保存单个实例的进程和运行状态
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Getter
@Setter
public class InstanceRuntime {

    private InstanceRunStatus status = InstanceRunStatus.STOPPED; // 实例运行状态
    private MinecraftServerProcess process; // 服务端进程
    private Integer exitCode;               // 进程退出码
    private String errorMessage;            // 错误信息
    private boolean stopTimedOut;           // 是否关服超时
    private boolean restartRequested;       // 关服后是否重新启动
    private long version;                   // 运行信息版本
    private CompletableFuture<Void> exitFuture = CompletableFuture.completedFuture(null); // 本次进程退出通知

    /**
     * 在实例锁内生成当前运行信息快照
     *
     * @param epoch 后端启动标识
     */
    public InstanceRuntimeInfo snapshot(String epoch) {
        return InstanceRuntimeInfo.builder()
            .status(status)
            .exitCode(exitCode)
            .errorMessage(errorMessage)
            .stopTimedOut(stopTimedOut)
            .epoch(epoch)
            .version(Long.toString(version))
            .build();
    }
}
