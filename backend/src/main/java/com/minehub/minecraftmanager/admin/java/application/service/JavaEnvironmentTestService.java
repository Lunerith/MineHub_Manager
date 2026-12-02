package com.minehub.minecraftmanager.admin.java.application.service;

import com.minehub.minecraftmanager.admin.java.infrastructure.config.JavaEnvironmentTestConfig;
import com.minehub.minecraftmanager.admin.java.interfaces.dto.JavaEnvironmentTestDTO;
import com.minehub.minecraftmanager.admin.java.interfaces.vo.JavaEnvironmentTestVO;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.regex.Matcher;

/**
 * 测试 Java 环境是否可用
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Service
public class JavaEnvironmentTestService {

    /**
     * 测试指定 Java 可执行文件
     *
     * @param dto Java 环境测试请求
     */
    public JavaEnvironmentTestVO test(JavaEnvironmentTestDTO dto) {
        Process process = null;
        FutureTask<String> outputTask = null;

        try {
            process = new ProcessBuilder(dto.getExecutablePath(), "-version")
                    .redirectErrorStream(true)
                    .start();

            InputStream input = process.getInputStream();
            outputTask = new FutureTask<>(() -> readOutput(input));
            Thread.ofVirtual().start(outputTask);

            long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(JavaEnvironmentTestConfig.TIMEOUT_SECONDS);
            if (!process.waitFor(JavaEnvironmentTestConfig.TIMEOUT_SECONDS, TimeUnit.SECONDS)) {
                return toVO("Java 环境测试超时");
            }

            long remaining = deadline - System.nanoTime();
            if (remaining <= 0) return toVO("Java 环境测试超时");

            String output = outputTask.get(remaining, TimeUnit.NANOSECONDS);
            if (process.exitValue() != 0) return toVO("Java 可执行文件运行失败");

            Matcher matcher = JavaEnvironmentTestConfig.VERSION_PATTERN.matcher(output);
            if (!matcher.find()) return toVO("无法识别 Java 版本");

            return JavaEnvironmentTestVO.builder()
                    .available(true)
                    .detectedVersion(matcher.group(1))
                    .build();
        } catch (IOException exception) {
            return toVO("Java 可执行文件不存在或无法启动");
        } catch (TimeoutException exception) {
            return toVO("Java 环境测试超时");
        } catch (ExecutionException exception) {
            return toVO("读取 Java 版本信息失败");
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            return toVO("Java 环境测试被中断");
        } finally {
            if (process != null) {
                if (process.isAlive()) process.destroyForcibly();
                try {
                    process.getInputStream().close();
                } catch (IOException ignored) {
                }
            }
            if (outputTask != null && !outputTask.isDone()) outputTask.cancel(true);
        }
    }

    /**
     * 读取进程输出并限制保留的数据量
     *
     * @param input 进程输出流
     */
    private String readOutput(InputStream input) throws IOException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        byte[] buffer = new byte[1024];
        int count;

        while ((count = input.read(buffer)) != -1) {
            int remaining = JavaEnvironmentTestConfig.MAX_OUTPUT_BYTES - output.size();
            if (remaining > 0) output.write(buffer, 0, Math.min(count, remaining));
        }

        return output.toString(StandardCharsets.UTF_8);
    }

    /**
     * 构造 Java 环境测试失败结果
     *
     * @param reason 测试失败原因
     */
    private JavaEnvironmentTestVO toVO(String reason) {
        return JavaEnvironmentTestVO.builder()
                .available(false)
                .reason(reason)
                .build();
    }
}
