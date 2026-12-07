package com.minehub.minecraftmanager.admin.instance.application.service;

import com.minehub.minecraftmanager.admin.common.domain.exception.BusinessException;
import com.minehub.minecraftmanager.admin.instance.infrastructure.constants.InstanceProcessConstants;
import com.minehub.minecraftmanager.admin.instance.interfaces.vo.InstanceLogVO;
import org.junit.jupiter.api.Test;

import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 验证实例日志缓存和游标
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

class InstanceLogServiceTest {

    /** 验证快照, 增量, 缓存重建和游标校验 */
    @Test
    void readsHistoryAndResets() {
        InstanceLogService service = new InstanceLogService();
        var empty = service.read(1L, null, null);
        InstanceLogVO first = service.add(1L, "stdout", "one");
        InstanceLogVO second = service.add(1L, "stderr", "two");
        assertEquals(empty.generation(), first.generation());
        assertEquals("1", first.sequence());
        assertEquals("2", second.sequence());
        assertEquals(java.util.List.of(second), service.read(1L, first.generation(), 1L).entries());
        assertThrows(BusinessException.class, () -> service.read(1L, first.generation(), null));
        assertTrue(service.read(1L, first.generation(), 3L).reset());
        service.remove(1L);
        var reset = service.read(1L, first.generation(), 2L);
        assertTrue(reset.reset());
        assertNotEquals(first.generation(), reset.generation());
        assertTrue(reset.entries().isEmpty());
    }

    /** 验证容量淘汰和字符边界 */
    @Test
    void truncatesWithoutBreakingSurrogates() {
        InstanceLogService service = new InstanceLogService();
        var first = service.add(1L, "stdout", "a😀" + "x".repeat(InstanceProcessConstants.LOG_MAX_CHARACTERS - 1));
        var snapshot = service.read(1L, first.generation(), 0L);
        assertTrue(snapshot.truncated());
        assertEquals("x".repeat(InstanceProcessConstants.LOG_MAX_CHARACTERS - 1), snapshot.entries().getFirst().content());
        assertFalse(service.read(1L, first.generation(), 1L).truncated());
    }

    /** 验证并发输出在缓存中具有连续序号 */
    @Test
    void ordersConcurrentWrites() throws InterruptedException {
        InstanceLogService service = new InstanceLogService();
        try (var executor = Executors.newFixedThreadPool(8)) {
            IntStream.range(0, 1000).forEach(i -> executor.submit(() -> service.add(1L, "stdout", "x")));
            executor.shutdown();
            assertTrue(executor.awaitTermination(10, TimeUnit.SECONDS));
        }
        var entries = service.read(1L, null, null).entries();
        assertEquals(1000, entries.size());
        for (int i = 0; i < entries.size(); i++) assertEquals(Integer.toString(i + 1), entries.get(i).sequence());
        assertTrue(service.read(2L, null, null).entries().isEmpty());
    }
}
