package com.minehub.minecraftmanager.admin.instance.infrastructure.process;

import com.minehub.minecraftmanager.admin.instance.infrastructure.config.InstanceProcessConfig;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.Charset;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 管理单个 Minecraft 服务端进程
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Slf4j
public class MinecraftServerProcess {

    private final List<String> command;
    private final Path workingDirectory;
    private final Charset charset;
    private final Listener listener;

    private Process process;
    private boolean started;
    private boolean stopping;

    /**
     * 创建服务端进程管理对象
     *
     * @param command          启动命令及参数
     * @param workingDirectory 服务端工作目录
     * @param charset          控制台输入编码
     * @param listener         进程事件回调
     */
    public MinecraftServerProcess(List<String> command, Path workingDirectory, Charset charset, Listener listener) {
        this.command = List.copyOf(command);
        this.workingDirectory = workingDirectory;
        this.charset = charset;
        this.listener = listener;
    }

    /** 启动服务端进程并通知上层接收输入输出流 */
    public void start() throws IOException {
        Process startedProcess;
        synchronized (this) {
            if (started) throw new IllegalStateException("当前进程对象已经启动过");
            startedProcess = new ProcessBuilder(command).directory(workingDirectory.toFile()).start();
            process = startedProcess;
            started = true;
        }

        startedProcess.onExit().whenComplete((exited, error) -> {
            if (error != null) {
                notifyError("监听服务端退出失败", error);
                return;
            }
            try { listener.onExit(exited.exitValue()); }
            catch (RuntimeException exception) { notifyError("处理服务端退出通知失败", exception); }
        });

        try {
            listener.onStreams(startedProcess.getOutputStream(), startedProcess.getInputStream(), startedProcess.getErrorStream());
        } catch (RuntimeException exception) {
            notifyError("服务端已启动, 但控制台连接失败", exception);
        }
    }

    /** 发送安全关服命令并等待进程退出 */
    public synchronized void stop() throws IOException {
        if (stopping) return;
        ensureRunning();
        writeLine("stop");
        stopping = true;
        Process stoppingProcess = process;
        Thread.ofVirtual().start(() -> waitForStop(stoppingProcess));
    }

    /**
     * 向服务端输入一行内容
     *
     * @param content 命令或其他输入内容
     */
    public synchronized void write(String content) throws IOException {
        ensureRunning();
        if (stopping) throw new IllegalStateException("服务端正在停止");
        if (content == null || content.contains("\n") || content.contains("\r")) {
            throw new IllegalArgumentException("输入内容必须为单行");
        }
        writeLine(content);
    }

    /** 确认进程已启动且仍在运行 */
    private void ensureRunning() {
        if (process == null || !process.isAlive()) throw new IllegalStateException("服务端未运行");
    }

    /**
     * 向进程输入流写入一行内容并刷新
     *
     * @param content 单行输入内容
     */
    private void writeLine(String content) throws IOException {
        OutputStream input = process.getOutputStream();
        input.write((content + "\n").getBytes(charset));
        input.flush();
    }

    /**
     * 等待进程安全退出并报告关服超时
     *
     * @param stoppingProcess 等待退出的进程
     */
    private void waitForStop(Process stoppingProcess) {
        try {
            if (stoppingProcess.waitFor(InstanceProcessConfig.STOP_TIMEOUT_SECONDS, TimeUnit.SECONDS)) return;
            synchronized (this) {
                if (!stoppingProcess.isAlive()) return;
            }
            try { listener.onStopTimeout(); }
            catch (RuntimeException exception) { notifyError("处理关服超时通知失败", exception); }
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            notifyError("等待服务端停止时被中断", exception);
        }
    }

    /**
     * 向上层报告异步错误
     *
     * @param message 错误说明
     * @param cause   异常原因
     */
    private void notifyError(String message, Throwable cause) {
        log.error(message, cause);
        try { listener.onError(message, cause); }
        catch (RuntimeException exception) { log.error("处理进程错误通知失败", exception); }
    }

    /** 接收进程流和生命周期事件 */
    public interface Listener {

        /**
         * 接收进程输入流和输出流, 快速返回并由上层并发消费两个输出流
         *
         * @param input  进程输入流, 通过 write 方法写入
         * @param output 进程标准输出流
         * @param error  进程错误输出流
         */
        void onStreams(OutputStream input, InputStream output, InputStream error);

        /**
         * 接收进程退出结果, 可能与其他回调并发执行
         *
         * @param exitCode 进程退出码
         */
        void onExit(int exitCode);

        /** 接收关服超时通知, 进程后续退出时仍会收到退出通知 */
        void onStopTimeout();

        /**
         * 接收进程封装中的异步错误
         *
         * @param message 错误说明
         * @param cause   异常原因
         */
        void onError(String message, Throwable cause);
    }
}
