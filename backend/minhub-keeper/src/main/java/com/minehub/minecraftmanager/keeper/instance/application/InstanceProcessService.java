package com.minehub.minecraftmanager.keeper.instance.application;

import com.minehub.minecraftmanager.common.process.ManagedProcess;
import com.minehub.minecraftmanager.common.process.ProcessLauncher;
import com.minehub.minecraftmanager.common.process.ProcessSpec;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * 管理 Keeper 启动的 Minecraft 实例进程
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Slf4j
@Service
public class InstanceProcessService {

    private static final long STOP_TIMEOUT_SECONDS = 60;

    private final Path instanceRoot;
    private final ProcessLauncher launcher = new ProcessLauncher();
    private final ConcurrentHashMap<String, Object> locks = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, InstanceProcess> processes = new ConcurrentHashMap<>();

    /**
     * 创建实例进程管理服务
     *
     * @param instanceRoot 允许的实例根目录
     */
    public InstanceProcessService(@Value("${minehub.instances.root}") String instanceRoot) {
        this.instanceRoot = Path.of(instanceRoot).toAbsolutePath().normalize();
    }

    /**
     * 启动指定实例
     *
     * @param instanceId 实例 ID
     * @param spec 进程启动配置
     * @throws IOException 启动失败或实例目录无效
     */
    public void start(String instanceId, ProcessSpec spec) throws IOException {
        synchronized (lockFor(instanceId)) {
            startProcess(instanceId, spec);
        }
    }

    /**
     * 向指定实例发送控制台命令
     *
     * @param instanceId 实例 ID
     * @param command 单行控制台命令
     * @throws IOException 写入命令失败
     */
    public void sendCommand(String instanceId, String command) throws IOException {
        Objects.requireNonNull(command, "command");
        if (command.isBlank() || command.indexOf('\n') >= 0 || command.indexOf('\r') >= 0) {
            throw new IllegalArgumentException("命令必须为非空单行文本");
        }
        synchronized (lockFor(instanceId)) {
            requireProcess(instanceId).process().writeLine(command);
        }
    }

    /**
     * 安全停止指定实例并等待退出
     *
     * @param instanceId 实例 ID
     * @throws IOException 停止失败或等待超时
     * @throws InterruptedException 等待时被中断
     */
    public void stop(String instanceId) throws IOException, InterruptedException {
        synchronized (lockFor(instanceId)) {
            stopProcess(instanceId);
        }
    }

    /**
     * 等待指定实例安全退出后重新启动
     *
     * @param instanceId 实例 ID
     * @throws IOException 停止或启动失败
     * @throws InterruptedException 等待时被中断
     */
    public void restart(String instanceId) throws IOException, InterruptedException {
        synchronized (lockFor(instanceId)) {
            InstanceProcess current = requireProcess(instanceId);
            stopProcess(instanceId);
            startProcess(instanceId, current.spec());
        }
    }

    /**
     * 获取实例操作锁
     *
     * @param instanceId 实例 ID
     * @return 实例操作锁
     */
    private Object lockFor(String instanceId) {
        if (instanceId == null || instanceId.isBlank()) throw new IllegalArgumentException("实例 ID 不能为空");
        return locks.computeIfAbsent(instanceId, key -> new Object());
    }

    /**
     * 获取正在运行的实例进程
     *
     * @param instanceId 实例 ID
     * @return 实例进程及启动配置
     */
    private InstanceProcess requireProcess(String instanceId) {
        InstanceProcess current = processes.get(instanceId);
        if (current == null || !current.process().isAlive()) throw new IllegalStateException("实例未运行: " + instanceId);
        return current;
    }

    /**
     * 校验目录并启动实例进程
     *
     * @param instanceId 实例 ID
     * @param spec 进程启动配置
     * @throws IOException 启动失败或实例目录无效
     */
    private void startProcess(String instanceId, ProcessSpec spec) throws IOException {
        Objects.requireNonNull(spec, "spec");
        InstanceProcess current = processes.get(instanceId);
        if (current != null && current.process().isAlive()) throw new IllegalStateException("实例已运行: " + instanceId);
        Path root = instanceRoot.toRealPath();
        Path directory = spec.workingDirectory().toRealPath();
        if (!directory.startsWith(root)) throw new IllegalArgumentException("实例目录超出允许的根目录");
        ProcessSpec resolved = new ProcessSpec(spec.command(), directory, spec.environment(), spec.charset());
        ManagedProcess process = launcher.start(resolved,
                line -> log.info("[{}] {}", instanceId, line),
                line -> log.warn("[{}] {}", instanceId, line));
        InstanceProcess started = new InstanceProcess(resolved, process);
        processes.put(instanceId, started);
        process.onExit().thenAccept(code -> {
            processes.remove(instanceId, started);
            log.info("实例 {} 已退出, 退出码: {}", instanceId, code);
        });
    }

    /**
     * 发送安全关服命令并等待进程退出
     *
     * @param instanceId 实例 ID
     * @throws IOException 停止失败或等待超时
     * @throws InterruptedException 等待时被中断
     */
    private void stopProcess(String instanceId) throws IOException, InterruptedException {
        InstanceProcess current = requireProcess(instanceId);
        current.process().writeLine("stop");
        try {
            int exitCode = current.process().onExit().get(STOP_TIMEOUT_SECONDS, TimeUnit.SECONDS);
            if (exitCode != 0) throw new IOException("实例关服异常, 退出码: " + exitCode);
        } catch (TimeoutException error) {
            throw new IOException("等待实例安全关服超时: " + instanceId, error);
        } catch (ExecutionException error) {
            throw new IOException("等待实例退出失败: " + instanceId, error.getCause());
        }
        processes.remove(instanceId, current);
    }

    private record InstanceProcess(ProcessSpec spec, ManagedProcess process) {}
}
