package com.minehub.minecraftmanager.admin.instance.infrastructure.process;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 验证服务端进程输入输出及安全关服
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

class MinecraftServerProcessTest {

    @TempDir
    Path directory;

    /** 启动进程后读写输入输出并安全退出 */
    @Test
    void startsWritesAndStops() throws Exception {
        TestListener listener = new TestListener();
        MinecraftServerProcess server = createServer(listener, "normal");
        assertThrows(IllegalStateException.class, () -> server.write("before"));
        server.start();
        try {
            assertEquals("ready", readLine(listener.output));
            assertEquals("error-ready", readLine(listener.error));
            assertThrows(IllegalStateException.class, server::start);
            assertThrows(IllegalArgumentException.class, () -> server.write("first\nsecond"));
            server.write("hello");
            assertEquals("received:hello", readLine(listener.output));
            server.stop();
            server.stop();
            assertTrue(listener.exit.await(10, TimeUnit.SECONDS));
            assertEquals(0, listener.exitCode.get());
            assertEquals(1, listener.exitCount.get());
            assertEquals(0, listener.timeoutCount.get());
            assertThrows(IllegalStateException.class, () -> server.write("after"));
        } finally {
            listener.release();
        }
    }

    /** 关服超时后通知上层并继续监听进程退出 */
    @Test
    void reportsTimeoutWithoutTerminatingProcess() throws Exception {
        TestListener listener = new TestListener();
        MinecraftServerProcess server = createServer(listener, "ignore-stop");
        server.start();
        try {
            assertEquals("ready", readLine(listener.output));
            assertEquals("error-ready", readLine(listener.error));
            server.stop();
            assertTrue(listener.timeout.await(70, TimeUnit.SECONDS));
            assertFalse(listener.exit.await(100, TimeUnit.MILLISECONDS));
            assertEquals(1, listener.timeoutCount.get());
            listener.release();
            assertTrue(listener.exit.await(10, TimeUnit.SECONDS));
            assertEquals(0, listener.exitCode.get());
        } finally {
            listener.release();
        }
    }

    /** 进程快速退出时先完成流回调再通知退出 */
    @Test
    void reportsExitAfterStreamsCallback() throws Exception {
        AtomicBoolean exitedDuringStreams = new AtomicBoolean();
        CountDownLatch exitCallback = new CountDownLatch(1);
        TestListener listener = new TestListener() {
            @Override
            public void onStreams(OutputStream input, InputStream output, InputStream error) {
                super.onStreams(input, output, error);
                try {
                    output.readAllBytes();
                    exitedDuringStreams.set(exitCallback.await(500, TimeUnit.MILLISECONDS));
                } catch (IOException | InterruptedException exception) {
                    throw new IllegalStateException(exception);
                }
            }

            @Override
            public void onExit(int code) {
                exitCallback.countDown();
                super.onExit(code);
            }
        };
        MinecraftServerProcess server = createServer(listener, "exit-immediately");
        server.start();
        assertFalse(exitedDuringStreams.get());
        assertTrue(listener.exit.await(10, TimeUnit.SECONDS));
        assertEquals(0, listener.exitCode.get());
        assertFalse(listener.failure.isDone());
    }

    /** 流回调失败时报告错误并继续监听进程退出 */
    @Test
    void reportsStreamCallbackFailure() throws Exception {
        TestListener listener = new TestListener() {
            @Override
            public void onStreams(OutputStream input, InputStream output, InputStream error) {
                super.onStreams(input, output, error);
                throw new IllegalStateException("callback failure");
            }
        };
        MinecraftServerProcess server = createServer(listener, "normal");
        server.start();
        try {
            assertEquals("服务端已启动, 但控制台连接失败", listener.failure.get(10, TimeUnit.SECONDS));
            server.stop();
            assertTrue(listener.exit.await(10, TimeUnit.SECONDS));
        } finally {
            listener.release();
        }
    }

    /** 启动失败时保留未运行状态 */
    @Test
    void reportsStartFailure() {
        MinecraftServerProcess server = new MinecraftServerProcess(
                List.of(directory.resolve("missing-java").toString()), directory, StandardCharsets.UTF_8, new TestListener());
        assertThrows(IOException.class, server::start);
        assertThrows(IllegalStateException.class, () -> server.write("hello"));
    }

    /**
     * 创建只运行测试程序的服务端进程
     *
     * @param listener 进程事件回调
     * @param mode     测试程序运行方式
     */
    private MinecraftServerProcess createServer(TestListener listener, String mode) {
        String java = Path.of(System.getProperty("java.home"), "bin", "java").toString();
        String classpath = System.getProperty("surefire.test.class.path", System.getProperty("java.class.path"));
        return new MinecraftServerProcess(List.of(java, "-cp", classpath, TestServer.class.getName(), mode), directory, StandardCharsets.UTF_8, listener);
    }

    /**
     * 在限时内读取测试进程输出
     *
     * @param reader 测试输出读取器
     */
    private String readLine(BufferedReader reader) throws Exception {
        CompletableFuture<String> result = new CompletableFuture<>();
        Thread.ofVirtual().start(() -> {
            try { result.complete(reader.readLine()); }
            catch (IOException exception) { result.completeExceptionally(exception); }
        });
        return result.get(10, TimeUnit.SECONDS);
    }

    /** 收集测试进程事件 */
    private static class TestListener implements MinecraftServerProcess.Listener {

        private OutputStream input;
        private BufferedReader output;
        private BufferedReader error;
        private final CountDownLatch exit = new CountDownLatch(1);
        private final CountDownLatch timeout = new CountDownLatch(1);
        private final AtomicInteger exitCode = new AtomicInteger(-1);
        private final AtomicInteger exitCount = new AtomicInteger();
        private final AtomicInteger timeoutCount = new AtomicInteger();
        private final CompletableFuture<String> failure = new CompletableFuture<>();

        /** 接收测试进程的输入输出流 */
        @Override
        public void onStreams(OutputStream input, InputStream output, InputStream error) {
            this.input = input;
            this.output = new BufferedReader(new InputStreamReader(output, StandardCharsets.UTF_8));
            this.error = new BufferedReader(new InputStreamReader(error, StandardCharsets.UTF_8));
        }

        /** 记录进程退出结果 */
        @Override
        public void onExit(int code) {
            exitCode.set(code);
            exitCount.incrementAndGet();
            exit.countDown();
        }

        /** 记录关服超时 */
        @Override
        public void onStopTimeout() {
            timeoutCount.incrementAndGet();
            timeout.countDown();
        }

        /** 记录回调错误 */
        @Override
        public void onError(String message, Throwable cause) {
            failure.complete(message);
        }

        /** 通知测试进程退出 */
        void release() {
            if (input == null) return;
            try { input.write("release\n".getBytes(StandardCharsets.UTF_8)); input.flush(); }
            catch (IOException ignored) { }
        }
    }

    /** 模拟接收标准输入的服务端 */
    public static class TestServer {

        /**
         * 模拟输出与关服响应
         *
         * @param args 测试运行参数
         */
        public static void main(String[] args) throws IOException {
            System.out.println("ready");
            System.err.println("error-ready");
            if (args[0].equals("exit-immediately")) return;
            BufferedReader input = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
            String line;
            while ((line = input.readLine()) != null) {
                if (line.equals("release") || line.equals("stop") && args[0].equals("normal")) return;
                if (!line.equals("stop")) System.out.println("received:" + line);
            }
        }
    }
}
