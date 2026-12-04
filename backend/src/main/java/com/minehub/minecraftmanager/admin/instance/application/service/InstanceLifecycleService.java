package com.minehub.minecraftmanager.admin.instance.application.service;

import com.minehub.minecraftmanager.admin.instance.domain.model.InstanceRuntimeInfo;
import com.minehub.minecraftmanager.admin.instance.application.runtime.InstanceRuntime;
import com.minehub.minecraftmanager.admin.instance.domain.model.InstanceConfig;
import com.minehub.minecraftmanager.admin.instance.domain.enums.InstanceRunStatus;
import com.minehub.minecraftmanager.admin.instance.domain.repository.InstanceConfigRepository;
import com.minehub.minecraftmanager.admin.instance.infrastructure.process.MinecraftServerProcess;
import com.minehub.minecraftmanager.admin.instance.infrastructure.constants.InstanceWsConstants;
import com.minehub.minecraftmanager.admin.instance.infrastructure.config.InstanceProcessConfig;
import com.minehub.minecraftmanager.admin.instance.interfaces.vo.InstanceLogVO;
import com.minehub.minecraftmanager.admin.instance.interfaces.vo.InstanceLogSnapshotVO;
import com.minehub.minecraftmanager.admin.common.interfaces.vo.WebSocketEnvelope;
import com.minehub.minecraftmanager.admin.instance.interfaces.vo.InstanceStatusEventVO;
import com.minehub.minecraftmanager.admin.instance.interfaces.assembler.InstanceRuntimeInterfaceAssembler;
import com.minehub.minecraftmanager.admin.common.domain.exception.BusinessException;
import com.minehub.minecraftmanager.admin.common.infrastructure.properties.MinehubProperties;
import com.minehub.minecraftmanager.admin.common.domain.enums.ResultCode;
import com.minehub.minecraftmanager.admin.java.application.service.JavaEnvironmentService;
import com.minehub.minecraftmanager.admin.java.domain.model.JavaEnvironmentInfo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import jakarta.annotation.PreDestroy;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.core.task.TaskRejectedException;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.StandardOpenOption;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 管理实例的启动和停止
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Service
@RequiredArgsConstructor
@Slf4j
public class InstanceLifecycleService {

    private volatile boolean shuttingDown;
    private final MinehubProperties properties;
    private final InstanceLogService instanceLogService;
    private final SimpMessagingTemplate messagingTemplate;
    private final AtomicLong droppedLogs = new AtomicLong();
    private final JavaEnvironmentService javaEnvironmentService;
    private final ThreadPoolTaskExecutor instanceLogPushExecutor;
    private final InstanceConfigRepository instanceConfigRepository;
    private final Map<Long, InstanceRuntime> runtimes = new ConcurrentHashMap<>();

    /**
     * 启动实例
     *
     * @param instanceId 实例 ID
     */
    public void start(Long instanceId) {
        InstanceConfig existing = instanceConfigRepository.findStandaloneById(instanceId).orElseThrow(() -> new BusinessException(ResultCode.NOT_FOUND, "单例服配置不存在"));
        InstanceRuntime runtime = runtimeFor(existing);
        synchronized (runtime) {
            if (shuttingDown) throw new BusinessException(ResultCode.CONFLICT, "管理端正在关闭, 无法启动实例");
            InstanceRunStatus status = runtime.getStatus();
            if (status == InstanceRunStatus.STARTING || status == InstanceRunStatus.RUNNING || status == InstanceRunStatus.STOPPING) {
                throw new BusinessException(ResultCode.CONFLICT, "实例正在启动或运行, 无法重复启动");
            }

            InstanceConfig config = instanceConfigRepository.findStandaloneById(instanceId).orElseThrow(() -> new BusinessException(ResultCode.NOT_FOUND, "单例服配置不存在"));
            JavaEnvironmentInfo javaEnvironment = javaEnvironmentService.findById(config.getJavaEnvironmentId());
            Path workingDirectory = properties.dataRoot().resolve(config.getWorkingDirectory());
            Path marker = workingDirectory.resolve(InstanceProcessConfig.RUNNING_MARKER_FILE);
            if (!Files.notExists(marker)) {
                runtime.setStatus(InstanceRunStatus.FAILED);
                runtime.setErrorMessage("检测到运行标记, 请确认原服务端进程已退出后恢复");
                publishStatus(instanceId, runtime);
                throw new BusinessException(ResultCode.CONFLICT, runtime.getErrorMessage());
            }
            if (!Files.isDirectory(workingDirectory)) throw new BusinessException(ResultCode.CONFLICT, "实例工作目录不存在或不可用");
            if (!Files.isRegularFile(workingDirectory.resolve(config.getCoreName()))) throw new BusinessException(ResultCode.CONFLICT, "实例核心文件不存在或不可用");
            if (!Files.isRegularFile(Path.of(javaEnvironment.executablePath()))) throw new BusinessException(ResultCode.CONFLICT, "Java 可执行文件不存在或不可用");

            CompletableFuture<Void> exitFuture = new CompletableFuture<>();
            MinecraftServerProcess process = new MinecraftServerProcess(
                buildStartCommand(config, javaEnvironment), workingDirectory, StandardCharsets.UTF_8,
                createListener(instanceId, runtime, marker, exitFuture)
            );
            try {
                Files.writeString(marker, "instanceId=" + instanceId + "\ncreatedAt=" + Instant.now() + "\n", StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE);
            } catch (FileAlreadyExistsException exception) {
                runtime.setStatus(InstanceRunStatus.FAILED);
                runtime.setErrorMessage("实例已有运行标记, 无法重复启动");
                publishStatus(instanceId, runtime);
                throw new BusinessException(ResultCode.CONFLICT, runtime.getErrorMessage());
            } catch (IOException exception) {
                runtime.setStatus(InstanceRunStatus.FAILED);
                runtime.setErrorMessage("创建实例运行标记失败, 请检查实例目录");
                publishStatus(instanceId, runtime);
                throw new BusinessException(ResultCode.INTERNAL_ERROR, "创建实例运行标记失败");
            }
            runtime.setProcess(process);
            runtime.setExitFuture(exitFuture);
            runtime.setExitCode(null);
            runtime.setErrorMessage(null);
            runtime.setStopTimedOut(false);
            runtime.setStatus(InstanceRunStatus.STARTING);
            publishStatus(instanceId, runtime);
            try {
                process.start();
                if (runtime.getStatus() == InstanceRunStatus.STARTING) {
                    runtime.setStatus(InstanceRunStatus.RUNNING);
                    publishStatus(instanceId, runtime);
                }
            } catch (IOException exception) {
                runtime.setStatus(InstanceRunStatus.FAILED);
                runtime.setErrorMessage("启动实例进程失败");
                try { Files.deleteIfExists(marker); }
                catch (IOException cleanupException) {
                    runtime.setErrorMessage("启动失败且运行标记清理失败, 请检查实例目录");
                    log.error("清理实例运行标记失败: {}", instanceId, cleanupException);
                }
                exitFuture.complete(null);
                publishStatus(instanceId, runtime);
                log.error("启动实例进程失败: {}", instanceId, exception);
                throw new BusinessException(ResultCode.INTERNAL_ERROR, "启动实例进程失败");
            } catch (RuntimeException exception) {
                runtime.setStatus(InstanceRunStatus.FAILED);
                runtime.setErrorMessage("启动结果无法确认, 已保留运行标记, 请检查原服务端进程");
                publishStatus(instanceId, runtime);
                log.error("无法确认实例启动结果: {}", instanceId, exception);
                throw new BusinessException(ResultCode.INTERNAL_ERROR, runtime.getErrorMessage());
            }
        }
    }

    /**
     * 安全停止实例
     *
     * @param instanceId 实例 ID
     */
    public void stop(Long instanceId) {
        instanceConfigRepository.findStandaloneById(instanceId).orElseThrow(() -> new BusinessException(ResultCode.NOT_FOUND, "单例服配置不存在"));
        InstanceRuntime runtime = runtimes.get(instanceId);
        if (runtime == null) throw new BusinessException(ResultCode.CONFLICT, "实例未运行");
        synchronized (runtime) {
            if (runtime.getStatus() == InstanceRunStatus.STOPPING) {
                runtime.setRestartRequested(false);
                return;
            }
            if (runtime.getStatus() != InstanceRunStatus.RUNNING || runtime.getProcess() == null) {
                throw new BusinessException(ResultCode.CONFLICT, "实例未运行");
            }
            requestStop(instanceId, runtime);
        }
    }

    /**
     * 安全重启实例
     *
     * @param instanceId 实例 ID
     */
    public void restart(Long instanceId) {
        instanceConfigRepository.findStandaloneById(instanceId).orElseThrow(() -> new BusinessException(ResultCode.NOT_FOUND, "单例服配置不存在"));
        InstanceRuntime runtime = runtimes.get(instanceId);
        if (runtime == null) throw new BusinessException(ResultCode.CONFLICT, "实例未运行");
        synchronized (runtime) {
            if (runtime.getStatus() != InstanceRunStatus.RUNNING || runtime.getProcess() == null) {
                throw new BusinessException(ResultCode.CONFLICT, "实例未运行或正在停止");
            }
            requestStop(instanceId, runtime);
            runtime.setRestartRequested(true);
        }
    }

    /**
     * 向运行中的实例发送命令
     *
     * @param instanceId 实例 ID
     * @param command    单行命令
     */
    public void sendCommand(Long instanceId, String command) {
        if ("stop".equals(command.trim()) || "/stop".equals(command.trim())) {
            stop(instanceId);
            return;
        }
        instanceConfigRepository.findStandaloneById(instanceId).orElseThrow(() -> new BusinessException(ResultCode.NOT_FOUND, "单例服配置不存在"));
        InstanceRuntime runtime = runtimes.get(instanceId);
        if (runtime == null) throw new BusinessException(ResultCode.CONFLICT, "实例未运行");
        synchronized (runtime) {
            if (runtime.getStatus() != InstanceRunStatus.RUNNING || runtime.getProcess() == null) {
                throw new BusinessException(ResultCode.CONFLICT, "实例未运行或正在停止");
            }
            try {
                runtime.getProcess().write(command);
            } catch (IllegalStateException exception) {
                throw new BusinessException(ResultCode.CONFLICT, "实例进程未运行, 请刷新状态");
            } catch (IOException exception) {
                runtime.setErrorMessage("发送实例命令失败");
                publishStatus(instanceId, runtime);
                log.error("发送实例命令失败: {}", instanceId, exception);
                throw new BusinessException(ResultCode.INTERNAL_ERROR, "发送实例命令失败");
            }
        }
    }

    /**
     * 查询实例运行信息
     *
     * @param instanceId 实例 ID
     */
    public InstanceRuntimeInfo getRuntime(Long instanceId) {
        InstanceConfig config = instanceConfigRepository.findStandaloneById(instanceId).orElseThrow(() -> new BusinessException(ResultCode.NOT_FOUND, "单例服配置不存在"));
        return getRuntime(config);
    }

    /**
     * 查询已取得配置的实例运行信息
     *
     * @param config 实例配置
     */
    InstanceRuntimeInfo getRuntime(InstanceConfig config) {
        InstanceRuntime runtime = runtimeFor(config);
        synchronized (runtime) {
            return runtime.snapshot();
        }
    }

    /**
     * 获取用于协调实例操作的运行对象
     *
     * @param config 实例配置
     */
    InstanceRuntime runtimeFor(InstanceConfig config) {
        return runtimes.computeIfAbsent(config.getId(), id -> {
            InstanceRuntime runtime = new InstanceRuntime();
            Path marker = properties.dataRoot().resolve(config.getWorkingDirectory()).resolve(InstanceProcessConfig.RUNNING_MARKER_FILE);
            if (!Files.notExists(marker)) {
                runtime.setStatus(InstanceRunStatus.FAILED);
                runtime.setErrorMessage("检测到遗留运行标记, 请确认原服务端进程已退出后恢复");
            }
            return runtime;
        });
    }

    /**
     * 在实例锁内请求安全关服并更新运行信息
     *
     * @param instanceId 实例 ID
     * @param runtime    实例运行状态
     */
    private void requestStop(Long instanceId, InstanceRuntime runtime) {
        try {
            runtime.getProcess().stop();
            if (!runtime.getExitFuture().isDone()) {
                runtime.setStatus(InstanceRunStatus.STOPPING);
                publishStatus(instanceId, runtime);
            }
        } catch (IOException exception) {
            runtime.setErrorMessage("发送关服命令失败");
            publishStatus(instanceId, runtime);
            log.error("发送实例关服命令失败: {}", instanceId, exception);
            throw new BusinessException(ResultCode.INTERNAL_ERROR, "发送关服命令失败");
        } catch (IllegalStateException exception) {
            throw new BusinessException(ResultCode.CONFLICT, "实例进程未运行, 请刷新状态");
        }
    }

    /**
     * 创建实例进程事件监听器
     *
     * @param instanceId 实例 ID
     * @param runtime    实例运行状态
     * @param marker     本次进程运行标记
     * @param exitFuture 本次进程退出通知
     */
    private MinecraftServerProcess.Listener createListener(Long instanceId, InstanceRuntime runtime, Path marker, CompletableFuture<Void> exitFuture) {
        return new MinecraftServerProcess.Listener() {
            /**
             * 接收并发消费的服务端输出流
             *
             * @param input  服务端输入流
             * @param output 服务端标准输出流
             * @param error  服务端错误输出流
             */
            @Override
            public void onStreams(OutputStream input, InputStream output, InputStream error) {
                drainStream(instanceId, runtime, "stdout", output);
                drainStream(instanceId, runtime, "stderr", error);
            }

            /**
             * 记录当前进程的退出结果
             *
             * @param exitCode 进程退出码
             */
            @Override
            public void onExit(int exitCode) {
                synchronized (runtime) {
                    if (runtime.getExitFuture() != exitFuture) return;
                    try {
                        runtime.setExitCode(exitCode);
                        try { Files.deleteIfExists(marker); }
                        catch (IOException exception) {
                            runtime.setRestartRequested(false);
                            runtime.setStatus(InstanceRunStatus.FAILED);
                            runtime.setErrorMessage("进程已退出但运行标记清理失败, 请检查实例目录");
                            publishStatus(instanceId, runtime);
                            log.error("清理实例运行标记失败: {}", instanceId, exception);
                            return;
                        }
                        if (runtime.isRestartRequested() && !shuttingDown) {
                            runtime.setRestartRequested(false);
                            if (exitCode != 0) {
                                runtime.setStatus(InstanceRunStatus.FAILED);
                                runtime.setErrorMessage("实例关服异常, 已取消重启");
                                publishStatus(instanceId, runtime);
                                return;
                            }
                            runtime.setStatus(InstanceRunStatus.STOPPED);
                            publishStatus(instanceId, runtime);
                            try { start(instanceId); }
                            catch (RuntimeException exception) {
                                if (runtime.getStatus() != InstanceRunStatus.FAILED) {
                                    runtime.setStatus(InstanceRunStatus.FAILED);
                                    runtime.setErrorMessage("重启实例失败");
                                    publishStatus(instanceId, runtime);
                                }
                                log.error("重启实例失败: {}", instanceId, exception);
                            }
                            return;
                        }
                        runtime.setRestartRequested(false);
                        runtime.setStatus(runtime.getStatus() == InstanceRunStatus.STOPPING ? InstanceRunStatus.STOPPED : InstanceRunStatus.FAILED);
                        publishStatus(instanceId, runtime);
                    } finally {
                        exitFuture.complete(null);
                    }
                }
            }

            /** 记录当前进程的关服超时 */
            @Override
            public void onStopTimeout() {
                synchronized (runtime) {
                    if (runtime.getExitFuture() == exitFuture && runtime.getStatus() == InstanceRunStatus.STOPPING) {
                        runtime.setStopTimedOut(true);
                        publishStatus(instanceId, runtime);
                    }
                }
            }

            /**
             * 记录当前进程的异步错误
             *
             * @param message 错误说明
             * @param cause   异常原因
             */
            @Override
            public void onError(String message, Throwable cause) {
                synchronized (runtime) {
                    if (runtime.getExitFuture() == exitFuture) {
                        runtime.setErrorMessage(message);
                        publishStatus(instanceId, runtime);
                    }
                }
            }
        };
    }

    /** 安全停止受管理的进程并按统一时限等待退出 */
    @PreDestroy
    public void shutdown() {
        shuttingDown = true;
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(InstanceProcessConfig.STOP_TIMEOUT_SECONDS);
        List<CompletableFuture<Void>> pending = new ArrayList<>();
        runtimes.forEach((instanceId, runtime) -> {
            CompletableFuture<Void> stopped = new CompletableFuture<>();
            pending.add(stopped);
            Thread.ofVirtual().start(() -> {
                try {
                    CompletableFuture<Void> exitFuture;
                    synchronized (runtime) {
                        runtime.setRestartRequested(false);
                        exitFuture = runtime.getExitFuture();
                        if (runtime.getProcess() != null && !exitFuture.isDone() && runtime.getStatus() != InstanceRunStatus.STOPPING) {
                            requestStop(instanceId, runtime);
                        }
                    }
                    exitFuture.whenComplete((result, error) -> {
                        if (error == null) stopped.complete(null);
                        else stopped.completeExceptionally(error);
                    });
                } catch (RuntimeException exception) {
                    log.error("管理端关闭时请求实例关服失败: {}", instanceId, exception);
                    stopped.completeExceptionally(exception);
                }
            });
        });
        for (CompletableFuture<Void> stopped : pending) {
            long remaining = deadline - System.nanoTime();
            if (remaining <= 0) {
                log.warn("管理端关闭等待实例退出的总时限已耗尽, 保留未退出实例的运行标记");
                break;
            }
            try { stopped.get(remaining, TimeUnit.NANOSECONDS); }
            catch (TimeoutException exception) {
                log.warn("等待实例安全退出超时, 保留未退出实例的运行标记");
                break;
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
                break;
            } catch (ExecutionException exception) {
                log.warn("实例未完成安全关服, 保留其运行标记");
            }
        }
    }

    /**
     * 持续消费服务端输出流
     *
     * @param instanceId 实例 ID
     * @param runtime    实例运行状态
     * @param streamType 输出流类型
     * @param stream     服务端输出流
     */
    private void drainStream(Long instanceId, InstanceRuntime runtime, String streamType, InputStream stream) {
        Thread.ofVirtual().start(() -> {
            try (Reader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
                char[] buffer = new char[4096];
                String pending = "";
                int count;
                while ((count = reader.read(buffer)) != -1) {
                    String chunk = pending + new String(buffer, 0, count);
                    pending = "";
                    if (Character.isHighSurrogate(chunk.charAt(chunk.length() - 1))) {
                        pending = chunk.substring(chunk.length() - 1);
                        chunk = chunk.substring(0, chunk.length() - 1);
                    }
                    if (!chunk.isEmpty()) pushLog(instanceId, runtime, streamType, chunk);
                }
                if (!pending.isEmpty()) pushLog(instanceId, runtime, streamType, pending);
            }
            catch (IOException exception) { log.error("读取实例进程输出失败: {}", instanceId, exception); }
        });
    }

    /**
     * 发布已更新的实例运行信息
     *
     * @param instanceId 实例 ID
     * @param runtime    实例运行状态
     */
    private void publishStatus(Long instanceId, InstanceRuntime runtime) {
        InstanceStatusEventVO data = InstanceRuntimeInterfaceAssembler.toStatusEvent(instanceId, runtime.snapshot());
        WebSocketEnvelope<InstanceStatusEventVO> envelope = new WebSocketEnvelope<>("instance", "status", "changed", data, Instant.now());
        try { messagingTemplate.convertAndSend(InstanceWsConstants.INSTANCE_STATUS_DESTINATION, envelope); }
        catch (RuntimeException exception) { log.error("推送实例状态失败: {}", instanceId, exception); }
    }

    /**
     * 使用实例运行对象与删除操作同步, 将日志写入缓存并提交到有界推送队列
     *
     * @param instanceId 实例 ID
     * @param runtime    实例运行状态
     * @param streamType 输出流类型
     * @param content    日志内容
     */
    @SuppressWarnings("SynchronizationOnLocalVariableOrMethodParameter")
    private void pushLog(Long instanceId, InstanceRuntime runtime, String streamType, String content) {
        InstanceLogVO data;
        synchronized (runtime) {
            if (runtime.isDeleted()) return;
            data = instanceLogService.add(instanceId, streamType, content);
        }
        WebSocketEnvelope<InstanceLogVO> envelope = new WebSocketEnvelope<>("instance", "log", "appended", data, Instant.now());
        String destination = InstanceWsConstants.INSTANCE_LOG_DESTINATION_TEMPLATE.formatted(instanceId);
        try {
            instanceLogPushExecutor.execute(() -> {
                try { messagingTemplate.convertAndSend(destination, envelope); }
                catch (RuntimeException exception) { log.error("推送实例日志失败: {}", instanceId, exception); }
            });
        } catch (TaskRejectedException exception) {
            long count = droppedLogs.incrementAndGet();
            if (count == 1 || count % 1000 == 0) log.warn("实例日志发送队列已满, 累计丢弃片段数: {}", count);
        }
    }

    /**
     * 构造服务端启动命令
     *
     * @param instanceConfig  实例配置
     * @param javaEnvironment Java 环境信息
     */
    private List<String> buildStartCommand(InstanceConfig instanceConfig, JavaEnvironmentInfo javaEnvironment) {
        List<String> command = new ArrayList<>();
        command.add(javaEnvironment.executablePath());
        command.add("-Xms" + instanceConfig.getMinMemoryMb() + "M");
        command.add("-Xmx" + instanceConfig.getMaxMemoryMb() + "M");
        command.addAll(instanceConfig.getJvmArguments());
        command.add("-jar");
        command.add(instanceConfig.getCoreName());
        command.add("nogui");
        return command;
    }

    /**
     * 清理已删除实例的日志
     *
     * @param instanceId 实例 ID
     */
    void removeLogs(Long instanceId) {
        instanceLogService.remove(instanceId);
    }

    /**
     * 读取实例日志快照
     *
     * @param instanceId 实例 ID
     * @param generation 缓存标识
     * @param after      上次读取的序号
     */
    public InstanceLogSnapshotVO readLogs(Long instanceId, String generation, Long after) {
        InstanceConfig config = instanceConfigRepository.findStandaloneById(instanceId)
            .orElseThrow(() -> new BusinessException(ResultCode.NOT_FOUND, "单例服配置不存在"));
        InstanceRuntime runtime = runtimeFor(config);
        synchronized (runtime) {
            if (runtime.isDeleted() || instanceConfigRepository.findStandaloneById(instanceId).isEmpty()) {
                throw new BusinessException(ResultCode.NOT_FOUND, "单例服配置不存在");
            }
            return instanceLogService.read(instanceId, generation, after);
        }
    }
}
