package com.minehub.minecraftmanager.keeper.instance.application;

import com.minehub.minecraftmanager.common.process.ManagedProcess;
import com.minehub.minecraftmanager.common.process.ProcessLauncher;
import com.minehub.minecraftmanager.common.process.ProcessSpec;
import jakarta.annotation.PreDestroy;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 串行执行实例操作并管理 Keeper 启动的进程
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Slf4j
@Service
public class InstanceProcessService {

    private static final String OCCUPANCY_FILE = ".minehub-instance-in-use";
    private static final int QUEUE_CAPACITY = 256;

    private final ProcessLauncher launcher;
    private final Map<String, RunningInstance> processes = new ConcurrentHashMap<>();
    private final ThreadPoolExecutor executor = new ThreadPoolExecutor(
        1, 1, 0, TimeUnit.SECONDS, new LinkedBlockingQueue<>(QUEUE_CAPACITY),
        task -> new Thread(task, "instance-operation"));
    private final Duration stopTimeout;
    private volatile boolean closing;

    /** 创建实例进程服务 */
    public InstanceProcessService() {
        this(new ProcessLauncher(), Duration.ofSeconds(60));
    }

    /**
     * 设置关服时限
     *
     * @param launcher 进程启动器
     * @param stopTimeout 安全关服时限
     */
    InstanceProcessService(ProcessLauncher launcher, Duration stopTimeout) {
        this.launcher = launcher;
        this.stopTimeout = stopTimeout;
    }

    /**
     * 排队启动指定实例
     *
     * @param instanceId 实例 ID
     * @param configuration 启动配置及校验逻辑
     * @return 进程创建结果
     */
    public CompletableFuture<Void> start(String instanceId, LaunchConfiguration configuration) {
        return submit(instanceId, () -> launch(instanceId, configuration, configuration.prepare()));
    }

    /**
     * 排队安全停止指定实例
     *
     * @param instanceId 实例 ID
     * @return 关服结果
     */
    public CompletableFuture<Void> stop(String instanceId) {
        return submit(instanceId, () -> stopProcess(requireRunning(instanceId), deadline()));
    }

    /**
     * 排队重启指定实例并重新校验启动配置
     *
     * @param instanceId 实例 ID
     * @return 重启结果
     */
    public CompletableFuture<Void> restart(String instanceId) {
        return submit(instanceId, () -> {
            RunningInstance current = requireRunning(instanceId);
            LaunchConfiguration configuration = current.configuration;
            configuration.prepare();
            stopProcess(current, deadline());
            try {
                launch(instanceId, configuration, configuration.prepare());
            } catch (IOException | RuntimeException error) {
                throw new IOException("旧实例已停止, 重新启动失败: " + instanceId, error);
            }
        });
    }

    /**
     * 提交任务并为拒绝和取消保留结果
     *
     * @param instanceId 实例 ID
     * @param operation 实例操作
     * @return 操作结果
     */
    private CompletableFuture<Void> submit(String instanceId, Operation operation) {
        if (instanceId == null || instanceId.isBlank()) {
            return CompletableFuture.failedFuture(new IllegalArgumentException("实例 ID 不能为空"));
        }
        if (closing) return CompletableFuture.failedFuture(new RejectedExecutionException("Keeper 正在关闭"));
        OperationTask task = new OperationTask(operation);
        try {
            executor.execute(task);
        } catch (RejectedExecutionException error) {
            task.result.completeExceptionally(error);
        }
        return task.result;
    }

    /**
     * 启动进程并在其退出后释放目录占用
     *
     * @param instanceId 实例 ID
     * @param configuration 可重新校验的启动配置
     * @param spec 已校验的进程配置
     */
    private synchronized void launch(String instanceId, LaunchConfiguration configuration, ProcessSpec spec) throws IOException {
        if (closing) throw new RejectedExecutionException("Keeper 正在关闭");
        if (processes.containsKey(instanceId)) throw new IllegalStateException("实例尚未完成退出: " + instanceId);

        Path marker = spec.workingDirectory().toRealPath().resolve(OCCUPANCY_FILE);
        try {
            Files.createFile(marker);
        } catch (FileAlreadyExistsException error) {
            throw new IllegalStateException("实例目录已被占用, 请先确认旧进程已退出: " + marker.getParent(), error);
        }

        ManagedProcess process;
        try {
            process = launcher.start(spec, line -> log.info("[{}] {}", instanceId, line),
                line -> log.warn("[{}] {}", instanceId, line));
        } catch (IOException error) {
            try {
                Files.delete(marker);
            } catch (IOException cleanupError) {
                error.addSuppressed(cleanupError);
            }
            throw error;
        }

        RunningInstance running = new RunningInstance(configuration, process);
        processes.put(instanceId, running);
        log.info("已创建实例 {} 的进程 {}, 工作目录: {}", instanceId, process.pid(), marker.getParent());
        process.onExit().thenAccept(code -> finishExit(instanceId, running, marker, code));
    }

    /**
     * 在进程退出后清理占用并通知等待者
     *
     * @param instanceId 实例 ID
     * @param running 已退出的实例
     * @param marker 实例目录占用标记
     * @param code 进程退出码
     */
    private void finishExit(String instanceId, RunningInstance running, Path marker, int code) {
        try {
            Files.delete(marker);
        } catch (IOException error) {
            processes.remove(instanceId, running);
            running.exit.completeExceptionally(error);
            log.error("无法释放实例目录占用: {}", marker, error);
            return;
        }
        processes.remove(instanceId, running);
        running.exit.complete(code);
        log.info("实例 {} 的进程 {} 已退出, 退出码: {}", instanceId, running.process.pid(), code);
    }

    /**
     * 获取指定实例的进程记录
     *
     * @param instanceId 实例 ID
     * @return 实例进程
     */
    private RunningInstance requireRunning(String instanceId) {
        RunningInstance running = processes.get(instanceId);
        if (running == null) throw new IllegalStateException("实例未运行: " + instanceId);
        return running;
    }

    /** 计算安全关服的截止时间 */
    private long deadline() {
        return System.nanoTime() + stopTimeout.toNanos();
    }

    /**
     * 在同一时限内发送关服命令并等待进程退出
     *
     * @param running 实例进程
     * @param deadline 安全关服截止时间
     */
    private void stopProcess(RunningInstance running, long deadline) throws IOException, InterruptedException {
        await(CompletableFuture.anyOf(running.requestStop(), running.exit), deadline, "发送关服命令");
        int exitCode = await(running.exit, deadline, "等待实例退出");
        if (exitCode != 0) throw new IOException("实例关服异常, 退出码: " + exitCode);
    }

    /**
     * 等待一个关服阶段完成
     *
     * @param result 阶段结果
     * @param deadline 安全关服截止时间
     * @param stage 当前关服阶段
     * @return 阶段结果
     */
    private <T> T await(CompletableFuture<T> result, long deadline, String stage) throws IOException, InterruptedException {
        try {
            return result.get(Math.max(0, deadline - System.nanoTime()), TimeUnit.NANOSECONDS);
        } catch (TimeoutException error) {
            throw new IOException(stage + "超时", error);
        } catch (ExecutionException error) {
            throw new IOException(stage + "失败", error.getCause());
        }
    }

    /** 取消未执行的任务并尝试安全关闭仍在运行的实例 */
    @PreDestroy
    public void close() {
        synchronized (this) {
            if (closing) return;
            closing = true;
        }
        executor.shutdownNow().forEach(task -> ((OperationTask) task).result.cancel(false));

        long deadline = deadline();
        var running = Map.copyOf(processes);
        running.values().forEach(RunningInstance::requestStop);
        for (var entry : running.entrySet()) {
            try {
                stopProcess(entry.getValue(), deadline);
            } catch (IOException error) {
                log.warn("Keeper 关闭时未能完成实例 {} 的安全关服", entry.getKey(), error);
            } catch (InterruptedException error) {
                Thread.currentThread().interrupt();
                return;
            }
        }
    }

    /** 支持在每次启动前重新生成并校验进程配置 */
    @FunctionalInterface
    public interface LaunchConfiguration {

        /** 校验当前启动环境并生成进程参数 */
        ProcessSpec prepare() throws IOException;
    }

    @FunctionalInterface
    private interface Operation {

        /** 执行实例操作 */
        void execute() throws IOException, InterruptedException;
    }

    private static final class OperationTask implements Runnable {

        private final Operation operation;
        private final CompletableFuture<Void> result = new CompletableFuture<>();

        /**
         * 创建可追踪结果的实例任务
         *
         * @param operation 实例操作
         */
        private OperationTask(Operation operation) {
            this.operation = operation;
        }

        /** 执行操作并完成结果 */
        @Override
        public void run() {
            if (result.isCancelled()) return;
            try {
                operation.execute();
                result.complete(null);
            } catch (InterruptedException error) {
                Thread.currentThread().interrupt();
                result.completeExceptionally(error);
            } catch (IOException | RuntimeException error) {
                result.completeExceptionally(error);
            } catch (Error error) {
                result.completeExceptionally(error);
                throw error;
            }
        }
    }

    private static final class RunningInstance {

        private final LaunchConfiguration configuration;
        private final ManagedProcess process;
        private final CompletableFuture<Integer> exit = new CompletableFuture<>();
        private CompletableFuture<Void> stopWrite;

        /**
         * 保存实例启动配置和进程句柄
         *
         * @param configuration 实例启动配置
         * @param process 实例进程
         */
        private RunningInstance(LaunchConfiguration configuration, ManagedProcess process) {
            this.configuration = configuration;
            this.process = process;
        }

        /** 发起关服写入并复用尚未确认的写入结果 */
        private synchronized CompletableFuture<Void> requestStop() {
            if (stopWrite == null) {
                stopWrite = CompletableFuture.runAsync(() -> {
                    if (!process.isAlive()) return;
                    try {
                        process.writeLine("stop");
                    } catch (IOException error) {
                        if (process.isAlive()) throw new UncheckedIOException(error);
                    }
                }, Thread::startVirtualThread);
            }
            return stopWrite;
        }
    }
}
