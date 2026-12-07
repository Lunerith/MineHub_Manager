package com.minehub.minecraftmanager.admin.instance.application.service;

import com.minehub.minecraftmanager.admin.common.domain.enums.ResultCode;
import com.minehub.minecraftmanager.admin.common.domain.exception.BusinessException;
import com.minehub.minecraftmanager.admin.instance.infrastructure.constants.InstanceProcessConstants;
import com.minehub.minecraftmanager.admin.instance.interfaces.vo.InstanceLogSnapshotVO;
import com.minehub.minecraftmanager.admin.instance.interfaces.vo.InstanceLogVO;
import org.springframework.stereotype.Service;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 管理实例的内存日志缓存
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Service
public class InstanceLogService {

    private final Map<Long, LogBuffer> buffers = new ConcurrentHashMap<>();

    /**
     * 追加实例日志并返回带序号的日志片段
     *
     * @param instanceId 实例 ID
     * @param stream     输出流类型
     * @param content    日志内容
     */
    public InstanceLogVO add(Long instanceId, String stream, String content) {
        LogBuffer buffer = buffers.computeIfAbsent(instanceId, id -> new LogBuffer());
        synchronized (buffer) {
            InstanceLogVO entry = InstanceLogVO.builder().instanceId(instanceId.toString())
                .generation(buffer.generation).sequence(Long.toString(buffer.nextSequence++))
                .stream(stream).content(content).build();
            buffer.entries.addLast(entry);
            buffer.characters += content.length();
            while (buffer.characters > InstanceProcessConstants.LOG_MAX_CHARACTERS) {
                InstanceLogVO first = buffer.entries.removeFirst();
                int excess = buffer.characters - InstanceProcessConstants.LOG_MAX_CHARACTERS;
                if (first.content().length() > excess) {
                    int start = excess;
                    if (Character.isLowSurrogate(first.content().charAt(start)) && Character.isHighSurrogate(first.content().charAt(start - 1))) start++;
                    buffer.entries.addFirst(first.toBuilder().content(first.content().substring(start)).build());
                    buffer.characters -= start;
                } else {
                    buffer.characters -= first.content().length();
                }
                buffer.trimmedSequence = Long.parseLong(first.sequence());
            }
            return entry;
        }
    }

    /**
     * 读取实例日志快照或指定序号后的日志
     *
     * @param instanceId 实例 ID
     * @param generation 缓存标识
     * @param after      上次读取的序号
     */
    public InstanceLogSnapshotVO read(Long instanceId, String generation, Long after) {
        if ((generation == null) != (after == null) || (after != null && after < 0)) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "日志游标无效");
        }
        LogBuffer buffer = buffers.computeIfAbsent(instanceId, id -> new LogBuffer());
        synchronized (buffer) {
            boolean reset = generation != null && (!buffer.generation.equals(generation) || after >= buffer.nextSequence);
            boolean truncated = after == null || reset ? buffer.trimmedSequence > 0 : after < buffer.trimmedSequence;
            List<InstanceLogVO> entries = buffer.entries.stream()
                .filter(entry -> after == null || reset || Long.parseLong(entry.sequence()) > after)
                .toList();
            return new InstanceLogSnapshotVO(buffer.generation, reset, truncated, entries);
        }
    }

    /**
     * 移除实例日志缓存
     *
     * @param instanceId 实例 ID
     */
    public void remove(Long instanceId) {
        buffers.remove(instanceId);
    }

    /** 保存单个实例的有界日志 */
    private static class LogBuffer {
        private final String generation = UUID.randomUUID().toString();
        private final Deque<InstanceLogVO> entries = new ArrayDeque<>();
        private long nextSequence = 1;
        private long trimmedSequence;
        private int characters;
    }
}
