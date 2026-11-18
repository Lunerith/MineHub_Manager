package com.minehub.minecraftmanager.common.process;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.UncheckedIOException;
import java.nio.charset.Charset;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import lombok.extern.slf4j.Slf4j;

/**
 * 管理由当前进程启动的子进程
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Slf4j
public final class ManagedProcess {

    private final Process process;
    private final BufferedWriter stdin;
    private final Object stdinLock = new Object();
    private final CompletableFuture<Integer> exitFuture;
    private final CompletableFuture<Void> outputFuture;

    /**
     * 创建进程封装并启动输出读取任务
     *
     * @param process       已启动的操作系统进程
     * @param charset       进程输入输出字符编码
     * @param stdoutHandler 标准输出处理函数
     * @param stderrHandler 标准错误处理函数
     */
    ManagedProcess(Process process, Charset charset, Consumer<String> stdoutHandler, Consumer<String> stderrHandler) {
        this.process = Objects.requireNonNull(process, "process");
        this.stdin = new BufferedWriter(new OutputStreamWriter(process.getOutputStream(), charset));
        CompletableFuture<Void> stdoutFuture = readOutput(process.getInputStream(), charset, stdoutHandler, "stdout");
        CompletableFuture<Void> stderrFuture = readOutput(process.getErrorStream(), charset, stderrHandler, "stderr");
        this.outputFuture = CompletableFuture.allOf(stdoutFuture, stderrFuture);
        this.exitFuture = process.onExit().thenApply(Process::exitValue);
    }

    /**
     * 向进程标准输入写入一行并立即刷新
     *
     * @param line          需要写入的内容
     * @throws IOException  写入失败或进程已退出
     */
    public void writeLine(String line) throws IOException {
        Objects.requireNonNull(line, "line");
        synchronized (stdinLock) {
            if (!process.isAlive()) throw new IOException("进程已退出, 无法写入标准输入");
            stdin.write(line);
            stdin.newLine();
            stdin.flush();
        }
    }

    /** 获取进程 ID */
    public long pid() { return process.pid(); }

    /** 判断进程是否仍在运行 */
    public boolean isAlive() { return process.isAlive(); }

    /** 请求操作系统终止进程 */
    public void destroy() { process.destroy(); }

    /** 强制终止进程 */
    public void destroyForcibly() { process.destroyForcibly(); }

    /** 获取进程退出结果 */
    public CompletableFuture<Integer> onExit() { return exitFuture.copy(); }

    /** 获取标准输出和标准错误读取完成的结果 */
    public CompletableFuture<Void> onOutputComplete() { return outputFuture.copy(); }

    /** 关闭进程标准输入 */
    public void closeInput() throws IOException { synchronized (stdinLock) { stdin.close(); } }

    /**
     * 异步读取进程输出
     *
     * @param stream 进程输出流
     * @param charset 输出字符编码
     * @param handler 输出行处理函数
     * @param streamName 输出流名称
     * @return 输出读取任务
     */
    private CompletableFuture<Void> readOutput(InputStream stream, Charset charset, Consumer<String> handler, String streamName) {
        CompletableFuture<Void> result = new CompletableFuture<>();
        Thread.startVirtualThread(() -> {
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(stream, charset))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    try { handler.accept(line); }
                    catch (RuntimeException error) { log.error("处理进程 {} 的 {} 输出失败", process.pid(), streamName, error); }
                }
            } catch (IOException error) {
                result.completeExceptionally(new UncheckedIOException(error));
                return;
            } catch (RuntimeException error) {
                result.completeExceptionally(error);
                return;
            } catch (Error error) {
                result.completeExceptionally(error);
                throw error;
            }
            result.complete(null);
        });
        return result;
    }
}
