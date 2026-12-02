package com.minehub.minecraftmanager.admin.instance.infrastructure.messaging;

import com.minehub.minecraftmanager.admin.instance.interfaces.vo.InstanceLogVO;
import com.minehub.minecraftmanager.admin.instance.interfaces.vo.InstanceStatusEventVO;
import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

import java.util.UUID;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 发布实例运行状态和实时日志
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Component
@RequiredArgsConstructor
@Slf4j
public class InstanceEventPublisher {

    private final SimpMessagingTemplate messagingTemplate;
    private final String epoch = UUID.randomUUID().toString();
    private final AtomicLong droppedLogs = new AtomicLong();
    private final ThreadPoolExecutor logExecutor = new ThreadPoolExecutor(1, 1, 0, TimeUnit.SECONDS,
        new ArrayBlockingQueue<>(2048), Thread.ofVirtual().name("instance-log-publisher-", 0).factory());

    /** 获取后端启动标识 */
    public String getEpoch() {
        return epoch;
    }

    /**
     * 发布实例运行信息
     *
     * @param event 实例运行状态事件
     */
    public void publishStatus(InstanceStatusEventVO event) {
        try { messagingTemplate.convertAndSend("/topic/instances/status", event); }
        catch (RuntimeException exception) { log.error("推送实例状态失败: {}", event.instanceId(), exception); }
    }

    /**
     * 异步发布实例日志片段
     *
     * @param event 实例日志事件
     */
    public void publishLog(InstanceLogVO event) {
        try {
            logExecutor.execute(() -> {
                try { messagingTemplate.convertAndSend("/topic/instances/" + event.instanceId() + "/logs", event); }
                catch (RuntimeException exception) { log.error("推送实例日志失败: {}", event.instanceId(), exception); }
            });
        } catch (java.util.concurrent.RejectedExecutionException exception) {
            long count = droppedLogs.incrementAndGet();
            if (count == 1 || count % 1000 == 0) log.warn("实例日志发送队列已满, 累计丢弃片段数: {}", count);
        }
    }

    /** 关闭日志发送队列 */
    @PreDestroy
    public void shutdown() {
        logExecutor.shutdown();
    }
}
