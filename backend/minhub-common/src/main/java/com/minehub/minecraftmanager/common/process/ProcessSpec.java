package com.minehub.minecraftmanager.common.process;

import java.nio.charset.Charset;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 描述进程启动参数
 *
 * @param command           启动命令和参数
 * @param workingDirectory  进程工作目录
 * @param environment       需要追加或覆盖的环境变量
 * @param charset           进程输入输出字符编码
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

public record ProcessSpec(List<String> command, Path workingDirectory, Map<String, String> environment, Charset charset) {

    /**
     * 校验并保存进程启动参数
     *
     * @param command           启动命令和参数
     * @param workingDirectory  进程工作目录
     * @param environment       需要追加或覆盖的环境变量
     * @param charset           进程输入输出字符编码
     */
    public ProcessSpec {
        command = List.copyOf(Objects.requireNonNull(command, "command"));
        Objects.requireNonNull(workingDirectory, "workingDirectory");
        environment = Map.copyOf(Objects.requireNonNull(environment, "environment"));
        Objects.requireNonNull(charset, "charset");
        if (command.isEmpty() || command.getFirst().isBlank()) throw new IllegalArgumentException("启动命令不能为空");
    }
}
