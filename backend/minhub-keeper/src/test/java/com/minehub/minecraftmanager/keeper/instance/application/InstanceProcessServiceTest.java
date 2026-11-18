package com.minehub.minecraftmanager.keeper.instance.application;

import com.minehub.minecraftmanager.common.process.ManagedProcess;
import com.minehub.minecraftmanager.common.process.ProcessLauncher;
import com.minehub.minecraftmanager.common.process.ProcessSpec;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * 验证实例进程操作及其异步生命周期
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

class InstanceProcessServiceTest {

    /** 验证重启前后重新校验, 安全关服后释放目录占用 */
    @Test
    void restartsAndStopsInSubmissionOrder(@TempDir Path directory) throws Exception {
        InstanceProcessService service = new InstanceProcessService();
        ProcessSpec spec = spec(directory, "normal");
        AtomicInteger validations = new AtomicInteger();
        try {
            var start = service.start("test", () -> {
                validations.incrementAndGet();
                return spec;
            });
            var duplicate = service.start("other", () -> spec);
            var restart = service.restart("test");
            var stop = service.stop("test");

            start.get(10, TimeUnit.SECONDS);
            assertInstanceOf(IllegalStateException.class, failure(duplicate));
            restart.get(10, TimeUnit.SECONDS);
            stop.get(10, TimeUnit.SECONDS);
            assertEquals(3, validations.get());
            assertEquals(List.of("start", "stop", "start", "stop"), Files.readAllLines(directory.resolve("events.txt")));
            assertFalse(Files.exists(directory.resolve(".minehub-instance-in-use")));
        } finally {
            service.close();
        }
    }

    /** 验证新 Keeper 遇到残留占用记录时拒绝启动 */
    @Test
    void rejectsExistingDirectoryOccupancy(@TempDir Path directory) throws Exception {
        Files.createFile(directory.resolve(".minehub-instance-in-use"));
        InstanceProcessService service = new InstanceProcessService();
        try {
            ProcessSpec spec = spec(directory, "normal");
            assertInstanceOf(IllegalStateException.class, failure(service.start("test", () -> spec)));
            assertFalse(Files.exists(directory.resolve("events.txt")));
        } finally {
            service.close();
        }
    }

    /** 验证 Keeper 正常退出会安全关服并释放目录 */
    @Test
    void stopsRunningInstanceOnClose(@TempDir Path directory) throws Exception {
        InstanceProcessService service = new InstanceProcessService();
        ProcessSpec spec = spec(directory, "normal");
        try {
            service.start("test", () -> spec).get(10, TimeUnit.SECONDS);
        } finally {
            service.close();
        }
        assertEquals(List.of("start", "stop"), Files.readAllLines(directory.resolve("events.txt")));
        assertFalse(Files.exists(directory.resolve(".minehub-instance-in-use")));
    }

    /** 验证重启预检失败时保留当前进程 */
    @Test
    void keepsRunningWhenRestartPreflightFails(@TempDir Path directory) throws Exception {
        InstanceProcessService service = new InstanceProcessService();
        ProcessSpec spec = spec(directory, "normal");
        AtomicInteger validations = new AtomicInteger();
        try {
            service.start("test", () -> {
                if (validations.incrementAndGet() > 1) throw new IOException("配置失效");
                return spec;
            }).get(10, TimeUnit.SECONDS);

            assertEquals("配置失效", failure(service.restart("test")).getMessage());
            assertTrue(Files.exists(directory.resolve(".minehub-instance-in-use")));
            service.stop("test").get(10, TimeUnit.SECONDS);
            assertEquals(List.of("start", "stop"), Files.readAllLines(directory.resolve("events.txt")));
        } finally {
            service.close();
        }
    }

    /** 验证关服超时后不会启动第二个进程 */
    @Test
    void keepsDirectoryOccupiedWhenStopTimesOut(@TempDir Path directory) throws Exception {
        InstanceProcessService service = new InstanceProcessService(new ProcessLauncher(), Duration.ofMillis(250));
        ProcessSpec spec = spec(directory, "ignore-stop");
        try {
            service.start("test", () -> spec).get(10, TimeUnit.SECONDS);
            assertEquals("等待实例退出超时", failure(service.restart("test")).getMessage());
            assertInstanceOf(IllegalStateException.class, failure(service.start("other", () -> spec)));
        } finally {
            service.close();
            Path pidFile = directory.resolve("pid.txt");
            if (Files.exists(pidFile)) {
                var process = ProcessHandle.of(Long.parseLong(Files.readString(pidFile)));
                if (process.isPresent()) {
                    process.get().destroyForcibly();
                    process.get().onExit().get(10, TimeUnit.SECONDS);
                }
            }
        }
    }

    /** 验证标准输入阻塞时仍能结束等待且不会重复发送 */
    @Test
    void timesOutWhenStopWriteBlocks(@TempDir Path directory) throws Exception {
        ProcessLauncher launcher = mock(ProcessLauncher.class);
        ManagedProcess process = mock(ManagedProcess.class);
        CompletableFuture<Integer> exit = new CompletableFuture<>();
        CountDownLatch release = new CountDownLatch(1);
        CountDownLatch writing = new CountDownLatch(1);
        ProcessSpec spec = spec(directory, "normal");
        when(launcher.start(eq(spec), any(), any())).thenReturn(process);
        when(process.isAlive()).thenReturn(true);
        when(process.onExit()).thenReturn(exit);
        doAnswer(call -> {
            writing.countDown();
            release.await();
            return null;
        }).when(process).writeLine("stop");

        InstanceProcessService service = new InstanceProcessService(launcher, Duration.ofMillis(250));
        try {
            service.start("test", () -> spec).get(10, TimeUnit.SECONDS);
            var stop = service.stop("test");
            assertTrue(writing.await(10, TimeUnit.SECONDS));
            assertEquals("发送关服命令超时", failure(stop).getMessage());
            assertEquals("发送关服命令超时", failure(service.stop("test")).getMessage());
            verify(process, times(1)).writeLine("stop");
            assertTrue(Files.exists(directory.resolve(".minehub-instance-in-use")));
        } finally {
            release.countDown();
            exit.complete(0);
            service.close();
        }
    }

    /** 验证关闭不执行队列里的启动任务并拒绝新任务 */
    @Test
    void cancelsQueuedOperationsOnClose(@TempDir Path directory) throws Exception {
        InstanceProcessService service = new InstanceProcessService();
        CountDownLatch entered = new CountDownLatch(1);
        CountDownLatch release = new CountDownLatch(1);
        ProcessSpec spec = spec(directory, "normal");
        try {
            var running = service.start("first", () -> {
                entered.countDown();
                try {
                    release.await();
                } catch (InterruptedException error) {
                    Thread.currentThread().interrupt();
                }
                return spec;
            });

            assertTrue(entered.await(10, TimeUnit.SECONDS));
            var queued = service.start("second", () -> spec);
            service.close();
            release.countDown();

            assertTrue(queued.isCancelled());
            assertInstanceOf(java.util.concurrent.RejectedExecutionException.class, failure(running));
            assertInstanceOf(java.util.concurrent.RejectedExecutionException.class, failure(service.start("third", () -> spec)));
            assertFalse(Files.exists(directory.resolve("events.txt")));
        } finally {
            release.countDown();
            service.close();
        }
    }

    /**
     * 获取操作失败原因
     *
     * @param result 实例操作结果
     * @return 原始异常
     */
    private static Throwable failure(CompletableFuture<Void> result) {
        return assertThrows(ExecutionException.class, () -> result.get(10, TimeUnit.SECONDS)).getCause();
    }

    /**
     * 创建模拟进程配置
     *
     * @param directory 模拟实例目录
     * @param behavior 模拟关服行为
     * @return 进程配置
     */
    private static ProcessSpec spec(Path directory, String behavior) throws Exception {
        String java = Path.of(System.getProperty("java.home"), "bin", "java").toString();
        String classes = Path.of(InstanceProcessServiceTest.class.getProtectionDomain().getCodeSource().getLocation().toURI()).toString();
        return new ProcessSpec(List.of(java, "-cp", classes, Fixture.class.getName(), behavior),
            directory, Map.of(), StandardCharsets.UTF_8);
    }

    /** 模拟可接收关服命令的服务端 */
    public static class Fixture {

        /**
         * 记录模拟进程的启动与停止
         *
         * @param args 模拟关服行为
         */
        public static void main(String[] args) throws Exception {
            Files.writeString(Path.of("pid.txt"), Long.toString(ProcessHandle.current().pid()));
            Path events = Path.of("events.txt");
            Files.writeString(events, "start\n", StandardOpenOption.CREATE, StandardOpenOption.APPEND);
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    if (!"stop".equals(line)) continue;
                    Files.writeString(events, "stop\n", StandardOpenOption.APPEND);
                    if ("ignore-stop".equals(args[0])) Thread.sleep(10_000);
                    return;
                }
            }
        }
    }
}
