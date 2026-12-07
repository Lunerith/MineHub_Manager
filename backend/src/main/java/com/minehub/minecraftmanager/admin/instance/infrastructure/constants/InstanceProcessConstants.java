package com.minehub.minecraftmanager.admin.instance.infrastructure.constants;

import lombok.experimental.UtilityClass;

/**
 * 定义实例进程配置
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@UtilityClass
public class InstanceProcessConstants {

    // 实例进程运行标记文件
    public final String RUNNING_MARKER_FILE = ".minehub-running";

    // 每个实例保留的日志字符上限
    public final int LOG_MAX_CHARACTERS = 200_000;

    // 安全关服等待时间
    public final long STOP_TIMEOUT_SECONDS = 60;
}
