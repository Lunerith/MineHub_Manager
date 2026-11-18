package com.minehub.minecraftmanager.common.process;

import java.io.IOException;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * 启动并封装操作系统进程
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

public final class ProcessLauncher {

    /**
     * 启动进程并开始读取输出
     *
     * @param spec 进程启动参数
     * @param stdoutHandler 标准输出处理函数
     * @param stderrHandler 标准错误处理函数
     * @return 已启动的进程
     * @throws IOException 启动进程失败
     */
    public ManagedProcess start(ProcessSpec spec, Consumer<String> stdoutHandler, Consumer<String> stderrHandler) throws IOException {
        Objects.requireNonNull(spec, "spec");
        Objects.requireNonNull(stdoutHandler, "stdoutHandler");
        Objects.requireNonNull(stderrHandler, "stderrHandler");
        ProcessBuilder builder = new ProcessBuilder(spec.command());
        builder.directory(spec.workingDirectory().toFile());
        builder.environment().putAll(spec.environment());
        Process process = builder.start();
        return new ManagedProcess(process, spec.charset(), stdoutHandler, stderrHandler);
    }
}
