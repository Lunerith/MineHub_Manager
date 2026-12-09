package com.minehub.minecraftmanager.admin.instance.application.service;

import com.minehub.minecraftmanager.admin.common.infrastructure.constants.MineHubPathConstants;
import com.minehub.minecraftmanager.admin.common.infrastructure.properties.MinehubProperties;
import com.minehub.minecraftmanager.admin.common.interfaces.vo.WebSocketEnvelope;
import com.minehub.minecraftmanager.admin.instance.interfaces.vo.InstanceLogSnapshotVO;
import com.minehub.minecraftmanager.admin.instance.interfaces.vo.InstanceLogVO;
import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributes;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

/**
 * 提供实例服务端日志读取和推送
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Slf4j
@Service
@RequiredArgsConstructor
public class InstanceLogService {

    private final MinehubProperties properties;
    private final SimpMessagingTemplate messagingTemplate;
    private final Map<Long, LogState> states = new ConcurrentHashMap<>();
    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();

    /**
     * 读取实例历史日志
     *
     * @param instanceId    实例 ID
     * @return              历史日志和读取位置
     */
    public InstanceLogSnapshotVO read(Long instanceId) throws IOException {
        // 与实时跟踪共用状态, 保证文件标识和读取位置一致
        LogState state = states.computeIfAbsent(instanceId, id -> new LogState());
        synchronized (state) { return readLines(instanceId, state, 0); }
    }

    /**
     * 开始跟踪实例日志
     *
     * @param instanceId 实例 ID
     */
    public void start(Long instanceId) {
        // 每个实例只启动一个日志跟踪任务
        LogState state = states.computeIfAbsent(instanceId, id -> new LogState());
        synchronized (state) {
            if (state.future != null && !state.future.isDone()) return;
            state.task = () -> {
                synchronized (state) {
                    if (state.future == null) return;
                    try {
                        // 从上次读取位置获取完整日志并推送
                        InstanceLogSnapshotVO snapshot = readLines(instanceId, state, state.offset);
                        for (InstanceLogVO entry : snapshot.entries()) {
                            WebSocketEnvelope<InstanceLogVO> message = new WebSocketEnvelope<>("instance", "log", "appended", entry, Instant.now());
                            messagingTemplate.convertAndSend("/topic/instances/" + instanceId + "/logs", message);
                        }
                        // 推送完成后记录本次读取位置
                        state.offset = Long.parseLong(snapshot.offset());
                    } catch (IOException | RuntimeException exception) { log.error("读取或推送实例日志失败, 实例 ID: {}", instanceId, exception); }
                }
            };
            state.future = scheduler.scheduleWithFixedDelay(state.task, 0, 1, TimeUnit.SECONDS);
        }
    }

    /**
     * 停止跟踪实例日志
     *
     * @param instanceId 实例 ID
     */
    public void stop(Long instanceId) {
        // 等待当前任务释放状态锁并取消定时跟踪
        LogState state = states.get(instanceId);
        if (state == null) return;
        synchronized (state) {
            if (state.future == null) return;
            state.future.cancel(false);

            // 进程退出后再读取一次, 获取最后写入的完整日志
            state.task.run();
            state.future = null;
            state.task = null;
        }
    }

    /**
     * 读取日志文件中的完整行
     *
     * @param instanceId 实例 ID
     * @param state      日志跟踪状态
     * @param start      开始读取的字节位置
     * @return 读取到的日志和结束位置
     */
    private InstanceLogSnapshotVO readLines(Long instanceId, LogState state, long start) throws IOException {
        // 定位实例服务端日志文件
        Path path = properties.dataRoot().resolve(MineHubPathConstants.INSTANCE_DIRECTORY).resolve(instanceId.toString()).resolve("logs").resolve("latest.log");

        // 文件尚未生成或已被移走时重置跟踪状态
        if (!Files.isRegularFile(path)) {
            if (state.fileKey != null) {
                state.fileKey = null;
                state.generation = UUID.randomUUID().toString();
                state.offset = 0;
                state.fileSize = 0;
            }
            return new InstanceLogSnapshotVO(state.generation, "0", List.of());
        }

        // 使用文件标识或创建时间识别日志文件
        BasicFileAttributes attributes = Files.readAttributes(path, BasicFileAttributes.class);
        Object fileKey = attributes.fileKey() != null ? attributes.fileKey() : attributes.creationTime();

        // 文件被替换或截断后, 使用新的标识并从头读取
        if (!Objects.equals(state.fileKey, fileKey)
            || attributes.size() < state.offset
            || attributes.size() < state.fileSize) {
            state.fileKey = fileKey;
            state.generation = UUID.randomUUID().toString();
            state.offset = 0;
            start = 0;
        }
        state.fileSize = attributes.size();

        // 从指定字节位置读取完整日志行
        List<InstanceLogVO> entries = new ArrayList<>();
        long offset = start;
        try (RandomAccessFile file = new RandomAccessFile(path.toFile(), "r")) {
            file.seek(start);
            while (true) {
                String line = file.readLine();
                if (line == null) break;
                long end = file.getFilePointer();

                // 文件末尾没有换行的内容留待下次读取
                file.seek(end - 1);
                int lastByte = file.read();
                file.seek(end);
                if (lastByte != '\n') break;

                // 将按字节读取的内容还原为 UTF-8 文本
                String content = new String(
                    line.getBytes(StandardCharsets.ISO_8859_1),
                    StandardCharsets.UTF_8
                );

                offset = end;
                entries.add(new InstanceLogVO(
                    instanceId.toString(),
                    state.generation,
                    Long.toString(offset),
                    content
                ));
            }
        }
        return new InstanceLogSnapshotVO(state.generation, Long.toString(offset), entries);
    }

    /** 关闭日志跟踪线程 */
    @PreDestroy
    public void shutdown() { scheduler.shutdownNow(); }

    /** 保存实例日志跟踪状态 */
    private static class LogState {

        private Object fileKey;                                     // 文件系统中的日志文件标识
        private String generation = UUID.randomUUID().toString();   // 当前日志文件的批次标识
        private long offset;                                        // 实时日志已读取的字节位置
        private long fileSize;                                      // 上次检查时的文件大小
        private Runnable task;                                      // 日志跟踪任务
        private ScheduledFuture<?> future;                          // 定时任务句柄
    }
}
