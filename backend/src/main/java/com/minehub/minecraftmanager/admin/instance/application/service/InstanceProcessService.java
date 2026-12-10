package com.minehub.minecraftmanager.admin.instance.application.service;

import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.minehub.minecraftmanager.admin.common.domain.enums.MineHubModule;
import com.minehub.minecraftmanager.admin.common.domain.enums.MineHubOperation;
import com.minehub.minecraftmanager.admin.common.domain.enums.MineHubType;
import com.minehub.minecraftmanager.admin.common.domain.enums.ResultCode;
import com.minehub.minecraftmanager.admin.common.domain.exception.BusinessException;
import com.minehub.minecraftmanager.admin.common.infrastructure.properties.MinehubProperties;
import com.minehub.minecraftmanager.admin.common.interfaces.vo.WebSocketEnvelope;
import com.minehub.minecraftmanager.admin.core.application.service.CoreService;
import com.minehub.minecraftmanager.admin.core.infrastructure.persistence.entity.CoreEntity;
import com.minehub.minecraftmanager.admin.instance.domain.enums.InstanceStatus;
import com.minehub.minecraftmanager.admin.instance.infrastructure.constants.InstanceWebSocketConstants;
import com.minehub.minecraftmanager.admin.instance.infrastructure.persistence.entity.InstanceEntity;
import com.minehub.minecraftmanager.admin.instance.infrastructure.persistence.mapper.InstanceMapper;
import com.minehub.minecraftmanager.admin.instance.interfaces.vo.InstanceLogVO;
import com.minehub.minecraftmanager.admin.java.application.service.JavaService;
import com.minehub.minecraftmanager.admin.java.infrastructure.persistence.entity.JavaEntity;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 提供实例进程管理服务
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Slf4j
@Service
@RequiredArgsConstructor
public class InstanceProcessService extends ServiceImpl<InstanceMapper, InstanceEntity> {

    private final CoreService coreService;                                              // 核心模块服务
    private final JavaService javaService;                                              // Java 模块服务
    private final ObjectMapper objectMapper;                                            // JSON 转换器
    private final MinehubProperties properties;                                         // 项目配置
    private final InstanceLogService instanceLogService;                                // 实例日志服务
    private final SimpMessagingTemplate messagingTemplate;                              // WebSocket 消息发送工具
    private final Map<Long, Object> instanceLocks = new ConcurrentHashMap<>();          // 实例操作锁
    private final Map<Long, Process> processes = new ConcurrentHashMap<>();             // 当前受管理的进程
    private final Map<Long, Process> stoppingProcesses = new ConcurrentHashMap<>();     // 已请求停止的进程
    private final Map<Long, Process> restartingProcesses = new ConcurrentHashMap<>();   // 正在重启的进程

    /**
     * 获取实例操作锁
     *
     * @param instanceId 实例 ID
     * @return 实例操作锁
     */
    private Object instanceLock(Long instanceId) { return instanceLocks.computeIfAbsent(instanceId, id -> new Object()); }

    /**
     * 启动指定实例的服务端进程
     *
     * @param instanceId    实例 ID
     * @throws IOException  启动准备或进程创建失败
     */
    public void start(Long instanceId) throws IOException {
        synchronized (instanceLock(instanceId)) {
            // 校验实例及其启动所需的文件
            InstanceEntity instance = getById(instanceId);
            if (instance == null) throw new BusinessException(ResultCode.NOT_FOUND, "当前实例不存在");
            if (instance.getInstanceStatus() != InstanceStatus.STOPPED) throw new BusinessException(ResultCode.CONFLICT, "当前实例无法启动");

            JavaEntity java = javaService.findById(instance.getInstanceJavaId());
            CoreEntity core = coreService.findById(instance.getInstanceCoreId());
            Path directory = properties.dataRoot().resolve(instance.getInstanceWorkingDirectory());
            Path coreFile = directory.resolve(Path.of(core.getCorePath()).getFileName());
            if (!Files.isDirectory(directory) || !Files.isRegularFile(coreFile)) throw new BusinessException(ResultCode.NOT_FOUND, "实例目录或核心文件不存在");

            // 准备启动参数
            List<String> jvmArguments = objectMapper.readValue(instance.getInstanceJvmArguments(), new TypeReference<>() {});
            List<String> command = new ArrayList<>();
            command.add(java.getJavaPath());
            command.add("-Xms" + instance.getInstanceMinMemoryMb() + "M");
            command.add("-Xmx" + instance.getInstanceMaxMemoryMb() + "M");
            command.addAll(jvmArguments);
            command.add("-jar");
            command.add(coreFile.getFileName().toString());
            command.add("nogui");

            // 创建运行标记, 遗留标记存在时禁止启动
            Path marker = directory.resolve(".minehub-running");
            try { Files.createFile(marker); }
            catch (FileAlreadyExistsException exception) { throw new BusinessException(ResultCode.CONFLICT, "实例运行状态需要人工确认"); }

            Process process;
            try {
                updateStatus(instanceId, InstanceStatus.STARTING);
                process = new ProcessBuilder(command).directory(directory.toFile()).start();
            } catch (IOException | RuntimeException exception) {
                // 确认进程未创建后清理运行标记并恢复状态
                try {
                    Files.deleteIfExists(marker);
                    updateStatus(instanceId, InstanceStatus.ERROR);
                } catch (IOException | RuntimeException cleanupException) { exception.addSuppressed(cleanupException); }
                throw exception;
            }

            // 登记进程并启动输出读取和退出监听
            registerProcess(instanceId, process, marker);
        }
    }

    /**
     * 请求安全停止指定实例
     *
     * @param instanceId    实例 ID
     * @throws IOException  向进程发送停止命令失败
     */
    public void stop(Long instanceId) throws IOException {
        Process process;

        synchronized (instanceLock(instanceId)) {
            // 校验实例和当前受管理的进程
            InstanceEntity instance = getById(instanceId);
            if (instance == null) throw new BusinessException(ResultCode.NOT_FOUND, "当前实例不存在");
            if (instance.getInstanceStatus() != InstanceStatus.STARTING && instance.getInstanceStatus() != InstanceStatus.STARTED) {
                throw new BusinessException(ResultCode.CONFLICT, "当前实例正在运行中");
            }
            if (restartingProcesses.containsKey(instanceId)) {
                throw new BusinessException(ResultCode.CONFLICT, "当前实例正在重启");
            }

            process = processes.get(instanceId);
            if (process == null || !process.isAlive()) throw new BusinessException(ResultCode.CONFLICT, "当前实例进程不可用");

            // 记录停止意图, 实际退出由退出监听处理
            updateStatus(instanceId, InstanceStatus.STOPPING);
            stoppingProcesses.put(instanceId, process);
        }

        // 不持有实例锁进行可能阻塞的进程输入操作
        synchronized (process) {
            process.getOutputStream().write("stop\n".getBytes(StandardCharsets.UTF_8));
            process.getOutputStream().flush();
        }
    }

    /**
     * 安全重启指定实例
     *
     * @param instanceId             实例 ID
     * @throws IOException           进程停止或启动失败
     * @throws InterruptedException  等待进程退出时被中断
     */
    public void restart(Long instanceId) throws IOException, InterruptedException {
        Process process;
        Path marker;

        synchronized (instanceLock(instanceId)) {
            // 校验实例状态和当前受管理的进程
            InstanceEntity instance = getById(instanceId);
            if (instance == null) throw new BusinessException(ResultCode.NOT_FOUND, "当前实例不存在");
            if (instance.getInstanceStatus() != InstanceStatus.STARTING && instance.getInstanceStatus() != InstanceStatus.STARTED) {
                throw new BusinessException(ResultCode.CONFLICT, "当前实例无法重启");
            }

            process = processes.get(instanceId);
            if (process == null || !process.isAlive()) throw new BusinessException(ResultCode.CONFLICT, "当前实例进程不可用");
            if (restartingProcesses.containsKey(instanceId)) throw new BusinessException(ResultCode.CONFLICT, "当前实例正在重启");

            marker = properties.dataRoot().resolve(instance.getInstanceWorkingDirectory()).resolve(".minehub-running");
            restartingProcesses.put(instanceId, process);
        }

        try {
            // 发送安全关服命令, 不持有实例锁等待进程退出
            stop(instanceId);
            if (!process.waitFor(60, TimeUnit.SECONDS)) throw new BusinessException(ResultCode.CONFLICT, "等待实例停止超时");

            synchronized (instanceLock(instanceId)) {
                // 退出回调可能尚未执行, 此处先完成旧进程清理
                if (processes.get(instanceId) == process) handleExit(instanceId, process, marker);

                InstanceEntity instance = getById(instanceId);
                if (instance == null) throw new BusinessException(ResultCode.NOT_FOUND, "当前实例不存在");
                if (processes.containsKey(instanceId) || instance.getInstanceStatus() != InstanceStatus.STOPPED) {
                    throw new BusinessException(ResultCode.CONFLICT, "实例未正常停止, 无法重启");
                }

                // 在同一实例锁内释放预留并启动新进程
                restartingProcesses.remove(instanceId, process);
                start(instanceId);
            }
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw exception;
        }
        finally { synchronized (instanceLock(instanceId)) { restartingProcesses.remove(instanceId, process); } }
    }

    /**
     * 更新实例状态
     *
     * @param instanceId 实例 ID
     * @param status     实例状态
     */
    private void updateStatus(Long instanceId, InstanceStatus status) {
        boolean updated = lambdaUpdate()
            .eq(InstanceEntity::getId, instanceId)
            .set(InstanceEntity::getInstanceStatus, status)
            .update();
        if (!updated) throw new BusinessException(ResultCode.INTERNAL_ERROR, "更新实例状态失败");
    }



    /**
     * 登记进程并启动输出读取和退出监听
     *
     * @param instanceId 实例 ID
     * @param process    已创建的进程
     * @param marker     运行标记路径
     */
    private void registerProcess(Long instanceId, Process process, Path marker) {
        // 先保存进程句柄, 退出处理与启动操作使用相同的实例锁
        processes.put(instanceId, process);
        process.onExit().thenAcceptAsync(exited -> handleExit(instanceId, exited, marker));

        // 使用有界队列隔离进程输出读取和 WebSocket 推送
        BlockingQueue<InstanceLogVO> logs = new ArrayBlockingQueue<>(1024);
        CountDownLatch readers = new CountDownLatch(2);
        AtomicLong dropped = new AtomicLong();

        Thread.startVirtualThread(() -> readOutput(instanceId, "stdout", process.getInputStream(), logs, readers, dropped));
        Thread.startVirtualThread(() -> readOutput(instanceId, "stderr", process.getErrorStream(), logs, readers, dropped));
        Thread.startVirtualThread(() -> sendLogs(instanceId, logs, readers, dropped));

        updateStatus(instanceId, InstanceStatus.STARTED);
    }

    /**
     * 读取进程输出并放入日志队列
     *
     * @param instanceId 实例 ID
     * @param stream     输出流类型
     * @param output     进程输出流
     * @param logs       待推送日志队列
     * @param readers    输出读取任务计数
     * @param dropped    已丢弃的日志行数
     */
    private void readOutput(Long instanceId, String stream, InputStream output, BlockingQueue<InstanceLogVO> logs, CountDownLatch readers, AtomicLong dropped) {
        try {
            instanceLogService.read(instanceId.toString(), stream, output, entry -> {
                if (!logs.offer(entry)) dropped.incrementAndGet();
            });
        }
        catch (IOException | RuntimeException exception) { log.error("读取实例日志失败, 实例 ID: {}, 输出流: {}", instanceId, stream, exception);}
        finally { readers.countDown(); }
    }

    /**
     * 推送队列中的实例日志
     *
     * @param instanceId 实例 ID
     * @param logs       待推送日志队列
     * @param readers    输出读取任务计数
     * @param dropped    已丢弃的日志行数
     */
    private void sendLogs(Long instanceId, BlockingQueue<InstanceLogVO> logs, CountDownLatch readers, AtomicLong dropped) {
        String destination = InstanceWebSocketConstants.INSTANCE_TOPIC + "/" + instanceId + InstanceWebSocketConstants.LOGS_SUFFIX;

        try {
            while (readers.getCount() > 0 || !logs.isEmpty()) {
                InstanceLogVO entry = logs.poll(1, TimeUnit.SECONDS);
                if (entry == null) continue;

                try {
                    WebSocketEnvelope<InstanceLogVO> event = new WebSocketEnvelope<>(
                        MineHubModule.INSTANCE,
                        MineHubType.LOG,
                        MineHubOperation.APPENDED,
                        entry,
                        Instant.now()
                    );
                    messagingTemplate.convertAndSend(destination, event);
                } catch (RuntimeException exception) { log.error("推送实例日志失败, 实例 ID: {}", instanceId, exception); }
            }
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            log.warn("实例日志推送任务被中断, 实例 ID: {}", instanceId);
        } finally { if (dropped.get() > 0) log.warn("实例日志队列已满, 实例 ID: {}, 丢弃行数: {}", instanceId, dropped.get()); }
    }

    /**
     * 处理已退出的进程
     *
     * @param instanceId 实例 ID
     * @param process    已退出的进程
     * @param marker     运行标记路径
     */
    private void handleExit(Long instanceId, Process process, Path marker) {
        synchronized (instanceLock(instanceId)) {
            if (processes.get(instanceId) != process) return;

            // 已请求停止且退出码为 0 时记录为正常停止
            boolean stopped = stoppingProcesses.get(instanceId) == process && process.exitValue() == 0;
            InstanceStatus status = stopped ? InstanceStatus.STOPPED : InstanceStatus.ERROR;

            try {
                Files.deleteIfExists(marker);
                updateStatus(instanceId, status);
                processes.remove(instanceId, process);
                stoppingProcesses.remove(instanceId, process);
            } catch (IOException | RuntimeException exception) { log.error("处理实例进程退出失败, 实例 ID: {}", instanceId, exception); }
        }
    }
}
