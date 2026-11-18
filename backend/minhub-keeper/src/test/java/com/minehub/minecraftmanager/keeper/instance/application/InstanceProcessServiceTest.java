package com.minehub.minecraftmanager.keeper.instance.application;

import com.minehub.minecraftmanager.common.process.ProcessSpec;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

/**
 * 验证实例进程操作
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

class InstanceProcessServiceTest {

    /** 验证启动, 命令, 重启和安全停止 */
    @Test
    void managesProcess(@TempDir Path directory) throws Exception {
        InstanceProcessService service = new InstanceProcessService(directory.toString());
        ProcessSpec spec = spec(directory);
        service.start("test", spec);
        try {
            awaitLines(directory.resolve("events.txt"), 1);
            assertThrows(IllegalStateException.class, () -> service.start("test", spec));
            assertThrows(IllegalArgumentException.class, () -> service.sendCommand("test", "one\ntwo"));
            service.sendCommand("test", "hello");
            awaitLines(directory.resolve("events.txt"), 2);
            service.restart("test");
            awaitLines(directory.resolve("events.txt"), 4);
            service.stop("test");
            assertEquals(List.of("start", "hello", "stop", "start", "stop"), Files.readAllLines(directory.resolve("events.txt")));
            assertThrows(IllegalStateException.class, () -> service.sendCommand("test", "hello"));
        } finally {
            try { service.stop("test"); } catch (IllegalStateException ignored) {}
        }
    }

    /** 验证不能在实例根目录之外启动 */
    @Test
    void rejectsOutsideRoot(@TempDir Path directory) throws Exception {
        Path root = Files.createDirectory(directory.resolve("root"));
        InstanceProcessService service = new InstanceProcessService(root.toString());
        assertThrows(IllegalArgumentException.class, () -> service.start("test", spec(directory)));
    }

    /**
     * 创建模拟进程配置
     *
     * @param directory 模拟实例目录
     * @return 进程配置
     */
    private static ProcessSpec spec(Path directory) throws Exception {
        String java = Path.of(System.getProperty("java.home"), "bin", "java").toString();
        String classes = Path.of(InstanceProcessServiceTest.class.getProtectionDomain().getCodeSource().getLocation().toURI()).toString();
        return new ProcessSpec(List.of(java, "-cp", classes, Fixture.class.getName()), directory, Map.of(), StandardCharsets.UTF_8);
    }

    /**
     * 等待模拟进程写入事件
     *
     * @param path 事件文件
     * @param count 预期事件数量
     */
    private static void awaitLines(Path path, int count) {
        assertTimeoutPreemptively(Duration.ofSeconds(10), () -> {
            while (!Files.exists(path) || Files.readAllLines(path).size() < count) Thread.sleep(25);
        });
    }

    /** 模拟可接收控制台命令的服务端 */
    public static class Fixture {

        /**
         * 接收命令并记录到工作目录
         *
         * @param args 启动参数
         */
        public static void main(String[] args) throws Exception {
            Path events = Path.of("events.txt");
            Files.writeString(events, "start\n", StandardOpenOption.CREATE, StandardOpenOption.APPEND);
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    Files.writeString(events, line + "\n", StandardOpenOption.APPEND);
                    if (line.equals("stop")) return;
                }
            }
        }
    }
}
