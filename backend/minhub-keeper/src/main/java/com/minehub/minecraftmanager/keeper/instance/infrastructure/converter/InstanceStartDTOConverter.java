package com.minehub.minecraftmanager.keeper.instance.infrastructure.converter;

import com.minehub.minecraftmanager.common.process.ProcessSpec;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

import com.minehub.minecraftmanager.keeper.instance.infrastructure.dto.InstanceStartDTO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * 校验实例启动参数并转换为通用进程配置
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Component
public class InstanceStartDTOConverter {

    private final Path dataDirectory;

    /**
     * 创建实例启动参数转换器
     *
     * @param dataDirectory 后端数据目录
     */
    public InstanceStartDTOConverter(@Value("${minehub.data-dir}") String dataDirectory) {
        this.dataDirectory = Path.of(dataDirectory).toAbsolutePath().normalize();
    }

    /**
     * 转换实例启动参数
     *
     * @param dto 实例启动参数
     * @return 通用进程启动配置
     * @throws IOException 路径不存在或无法访问
     */
    public ProcessSpec convert(InstanceStartDTO dto) throws IOException {
        Objects.requireNonNull(dto, "dto");
        Path javaPath = resolveJavaPath(dto.javaPath());
        Path workingDirectory = resolveWorkingDirectory(dto.workingDirectory());
        String serverJar = validateServerJar(workingDirectory, dto.serverJar());
        List<String> jvmArguments = validateJvmArguments(dto.jvmArguments());
        validateMemory(dto.minMemoryMb(), dto.maxMemoryMb());
        List<String> command = new ArrayList<>();
        command.add(javaPath.toString());
        command.add("-Xms" + dto.minMemoryMb() + "M");
        command.add("-Xmx" + dto.maxMemoryMb() + "M");
        command.addAll(jvmArguments);
        command.add("-jar");
        command.add(serverJar);
        return new ProcessSpec(
            command,
            workingDirectory,
            Map.of(),
            StandardCharsets.UTF_8
        );
    }

    /**
     * 校验 Java 可执行文件路径
     *
     * @param value Java 可执行文件路径
     * @return 规范化后的 Java 可执行文件路径
     * @throws IOException 路径不存在或无法访问
     */
    private Path resolveJavaPath(String value) throws IOException {
        if (value == null || value.isBlank()) throw new IllegalArgumentException("Java 路径不能为空");
        Path javaPath = Path.of(value).toRealPath();
        if (!Files.isRegularFile(javaPath)) throw new IllegalArgumentException("Java 路径必须指向文件");
        if (!Files.isExecutable(javaPath)) throw new IllegalArgumentException("Java 文件不可执行");
        return javaPath;
    }

    /**
     * 校验实例工作目录是否位于数据目录内
     *
     * @param value 实例工作目录
     * @return 规范化后的实例工作目录
     * @throws IOException 路径不存在或无法访问
     */
    private Path resolveWorkingDirectory(String value) throws IOException {
        if (value == null || value.isBlank()) throw new IllegalArgumentException("实例工作目录不能为空");
        Path root = dataDirectory.toRealPath();
        Path requested = Path.of(value);
        Path workingDirectory = requested.isAbsolute() ? requested.toRealPath() : root.resolve(requested).toRealPath();
        if (!Files.isDirectory(workingDirectory)) throw new IllegalArgumentException("实例工作目录必须是目录");
        if (!workingDirectory.startsWith(root)) throw new IllegalArgumentException("实例工作目录超出数据目录");
        return workingDirectory;
    }

    /**
     * 校验服务端核心文件
     *
     * @param workingDirectory 实例工作目录
     * @param value 服务端核心文件名称
     * @return 已校验的核心文件名称
     * @throws IOException 路径不存在或无法访问
     */
    private String validateServerJar(Path workingDirectory, String value) throws IOException {
        if (value == null || value.isBlank()) throw new IllegalArgumentException("服务端核心文件名称不能为空");
        Path name = Path.of(value);
        if (name.isAbsolute()
            || name.getNameCount() != 1
            || !name.getFileName().toString().equals(value)
            || value.equals(".")
            || value.equals("..")) {
            throw new IllegalArgumentException("服务端核心必须是工作目录下的文件名");
        }
        if (!value.toLowerCase(Locale.ROOT).endsWith(".jar")) throw new IllegalArgumentException("服务端核心文件必须是 JAR 文件");
        Path serverJar = workingDirectory.resolve(name).toRealPath();
        if (!serverJar.startsWith(workingDirectory) || !Files.isRegularFile(serverJar)) throw new IllegalArgumentException("服务端核心文件不在实例工作目录内");
        return value;
    }

    /**
     * 校验并复制虚拟机参数
     *
     * @param arguments 虚拟机参数
     * @return 已校验的虚拟机参数
     */
    private List<String> validateJvmArguments(List<String> arguments) {
        Objects.requireNonNull(arguments, "jvmArguments");
        List<String> result = List.copyOf(arguments);
        for (String argument : result) {
            if (argument.isBlank()) throw new IllegalArgumentException("虚拟机参数不能为空");
            if (argument.startsWith("-Xms") || argument.startsWith("-Xmx")) throw new IllegalArgumentException("内存由 minMemoryMb 和 maxMemoryMb 统一配置, 不能重复设置 -Xms 或 -Xmx");
        }
        return result;
    }

    /**
     * 校验初始内存和最大内存
     *
     * @param minMemoryMb 初始内存, 单位为 MB
     * @param maxMemoryMb 最大内存, 单位为 MB
     */
    private void validateMemory(long minMemoryMb, long maxMemoryMb) {
        if (minMemoryMb <= 0 || maxMemoryMb <= 0) throw new IllegalArgumentException("初始内存和最大内存必须大于 0 MB");
        if (minMemoryMb > maxMemoryMb) throw new IllegalArgumentException("初始内存不能大于最大内存");
    }
}
