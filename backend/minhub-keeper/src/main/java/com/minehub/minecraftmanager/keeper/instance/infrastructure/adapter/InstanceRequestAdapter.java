package com.minehub.minecraftmanager.keeper.instance.infrastructure.adapter;

import com.minehub.minecraftmanager.common.process.ProcessSpec;
import com.minehub.minecraftmanager.keeper.instance.infrastructure.dto.InstanceRequestDTO;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * 校验实例启动参数并转换为通用进程配置
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Component
public class InstanceRequestAdapter {

    private static final Set<String> ALLOWED_JVM_ARGUMENTS = Set.of(
        "-XX:+UseG1GC",
        "-XX:+UseSerialGC",
        "-XX:+UseParallelGC",
        "-XX:+UseZGC"
    );

    private final Path dataDirectory;
    private final Path javaExecutable;

    /**
     * 使用当前 Java 运行时创建实例请求适配器
     *
     * @param dataDirectory Keeper 允许访问的实例数据目录
     */
    public InstanceRequestAdapter(String dataDirectory) {
        this(dataDirectory, "");
    }

    /**
     * 创建实例请求适配器并指定 Keeper 允许使用的 Java
     *
     * @param dataDirectory Keeper 允许访问的实例数据目录
     * @param javaExecutable Keeper 配置的 Java 可执行文件路径
     */
    @Autowired
    public InstanceRequestAdapter(
        @Value("${minehub.data-dir}") String dataDirectory,
        @Value("${minehub.instance.java-path:}") String javaExecutable
    ) {
        this.dataDirectory = Path.of(dataDirectory).toAbsolutePath().normalize();
        this.javaExecutable = javaExecutable.isBlank() ? currentJavaExecutable() : Path.of(javaExecutable).toAbsolutePath().normalize();
    }

    /**
     * 转换实例启动参数
     *
     * @param dto 实例启动参数
     * @return 通用进程启动配置
     * @throws IOException 路径不存在或无法访问
     */
    public ProcessSpec convert(InstanceRequestDTO dto) throws IOException {
        Objects.requireNonNull(dto, "dto");
        validateMemory(dto.minMemoryMb(), dto.maxMemoryMb());
        List<String> jvmArguments = validateJvmArguments(dto.jvmArguments());
        Path javaPath = resolveJavaPath(dto.javaPath());
        Path workingDirectory = resolveWorkingDirectory(dto.workingDirectory());
        Path serverJar = resolveServerJar(workingDirectory, dto.serverJar());
        List<String> command = new ArrayList<>();
        command.add(javaPath.toString());
        command.add("-Xms" + dto.minMemoryMb() + "M");
        command.add("-Xmx" + dto.maxMemoryMb() + "M");
        command.addAll(jvmArguments);
        command.add("-jar");
        command.add(serverJar.toString());
        return new ProcessSpec(
            command,
            workingDirectory,
            Map.of(),
            StandardCharsets.UTF_8
        );
    }

    /**
     * 解析 Keeper 允许使用的 Java 并校验请求中的可选路径
     *
     * @param value 请求指定的 Java 可执行文件路径
     * @return 规范化后的 Java 可执行文件路径
     * @throws IOException 路径不存在或无法访问
     */
    private Path resolveJavaPath(String value) throws IOException {
        Path javaPath = javaExecutable.toRealPath();
        if (!Files.isRegularFile(javaPath) || !Files.isExecutable(javaPath)) {
            throw new IOException("Keeper 配置的 Java 路径不可执行");
        }
        if (value != null && !value.isBlank() && !javaPath.equals(Path.of(value).toRealPath())) {
            throw new IllegalArgumentException("请求指定的 Java 与 Keeper 配置不一致");
        }
        return javaPath;
    }

    /** 获取 Keeper 当前 Java 的可执行文件路径 */
    private static Path currentJavaExecutable() {
        boolean windows = System.getProperty("os.name").startsWith("Windows");
        return Path.of(System.getProperty("java.home"), "bin", windows ? "java.exe" : "java");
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
     * @return 已校验的核心文件真实路径
     * @throws IOException 路径不存在或无法访问
     */
    private Path resolveServerJar(Path workingDirectory, String value) throws IOException {
        if (value == null || value.isBlank()) throw new IllegalArgumentException("服务端核心文件名称不能为空");
        Path name = Path.of(value);
        if (name.isAbsolute()
            || name.getNameCount() != 1
            || !name.getFileName().toString().equals(value)
            || ".".equals(value)
            || "..".equals(value)) {
            throw new IllegalArgumentException("服务端核心必须是工作目录下的文件名");
        }
        if (!value.toLowerCase(Locale.ROOT).endsWith(".jar")) throw new IllegalArgumentException("服务端核心文件必须是 JAR 文件");
        Path serverJar = workingDirectory.resolve(name).toRealPath();
        if (!serverJar.startsWith(workingDirectory) || !Files.isRegularFile(serverJar)) throw new IllegalArgumentException("服务端核心文件不在实例工作目录内");
        return serverJar;
    }

    /**
     * 校验并复制虚拟机参数
     *
     * @param arguments 虚拟机参数
     * @return 已校验的虚拟机参数
     */
    private List<String> validateJvmArguments(List<String> arguments) {
        Objects.requireNonNull(arguments, "jvmArguments");
        if (arguments.size() > 1) throw new IllegalArgumentException("只能指定一种垃圾回收器");
        for (String argument : arguments) {
            if (argument == null || !ALLOWED_JVM_ARGUMENTS.contains(argument)) {
                throw new IllegalArgumentException("仅允许指定 Keeper 支持的垃圾回收器参数");
            }
        }
        return List.copyOf(arguments);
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
