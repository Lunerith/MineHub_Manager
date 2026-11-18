package com.minehub.minecraftmanager.keeper.instance.interfaces;

import com.minehub.minecraftmanager.common.process.ProcessSpec;
import com.minehub.minecraftmanager.common.websocket.WebSocketMessage;
import com.minehub.minecraftmanager.keeper.instance.application.InstanceProcessService;
import com.minehub.minecraftmanager.keeper.instance.application.InstanceProcessService.LaunchConfiguration;
import com.minehub.minecraftmanager.keeper.instance.infrastructure.adapter.InstanceRequestAdapter;
import com.minehub.minecraftmanager.keeper.instance.infrastructure.dto.InstanceRequestDTO;
import com.minehub.minecraftmanager.keeper.instance.infrastructure.handler.InstanceMessageHandler;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.ArgumentCaptor;
import tools.jackson.databind.json.JsonMapper;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * 验证实例启动参数转换与服务接入
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

class InstanceStartHandlerTest {

    /** 验证有效配置转换后传入进程服务 */
    @Test
    void convertsAndStarts(@TempDir Path root) throws Exception {
        Path instance = Files.createDirectory(root.resolve("instance"));
        Path jar = Files.createFile(instance.resolve("server.jar"));
        InstanceProcessService service = mock(InstanceProcessService.class);
        when(service.start(eq("one"), any(LaunchConfiguration.class))).thenReturn(CompletableFuture.completedFuture(null));
        InstanceMessageHandler handler = handler(root, service);
        handler.handle(WebSocketMessage.request("test", "instance", "start", Map.of(
            "instanceId", "one", "jvmArguments", List.of("-XX:+UseG1GC"), "workingDirectory", "instance",
            "minMemoryMb", 512, "maxMemoryMb", 1024, "serverJar", "server.jar")));

        var configuration = ArgumentCaptor.forClass(LaunchConfiguration.class);
        verify(service).start(eq("one"), configuration.capture());
        ProcessSpec spec = configuration.getValue().prepare();
        assertEquals(instance.toRealPath(), spec.workingDirectory());
        assertEquals(List.of(javaPath().toRealPath().toString(), "-Xms512M", "-Xmx1024M",
            "-XX:+UseG1GC", "-jar", jar.toRealPath().toString()), spec.command());
    }

    /** 验证每次准备进程配置时都拒绝无效参数及未授权的 Java */
    @Test
    void rejectsInvalidConfig(@TempDir Path root, @TempDir Path outside) throws Exception {
        Path instance = Files.createDirectory(root.resolve("instance"));
        Files.createFile(instance.resolve("server.jar"));
        Path java = javaPath().toRealPath();
        Path otherJava = Files.copy(java, outside.resolve(java.getFileName()), StandardCopyOption.COPY_ATTRIBUTES);
        assertTrue(Files.isExecutable(otherJava));
        InstanceRequestAdapter adapter = new InstanceRequestAdapter(root.toString());
        for (InstanceRequestDTO request : List.of(
            dto(outside.toString(), 512, 1024, List.of(), "server.jar"),
            dto("instance", 1024, 512, List.of(), "server.jar"),
            dto("instance", 512, 1024, List.of("-Xmx2G"), "server.jar"),
            dto("instance", 512, 1024, List.of("-Dexample=true"), "server.jar"),
            dto("instance", 512, 1024, List.of(), "../server.jar"),
            new InstanceRequestDTO("one", otherJava.toString(), List.of(), "instance", 512, 1024, "server.jar")
        )) {
            assertThrows(IllegalArgumentException.class, () -> adapter.convert(request));
        }
    }

    /** 验证停止和重启只使用实例 ID */
    @Test
    void routesStopAndRestart(@TempDir Path root) {
        InstanceProcessService service = mock(InstanceProcessService.class);
        when(service.stop("one")).thenReturn(CompletableFuture.completedFuture(null));
        when(service.restart("one")).thenReturn(CompletableFuture.completedFuture(null));
        InstanceMessageHandler handler = handler(root, service);
        handler.handle(WebSocketMessage.request("2", "instance", "stop", Map.of("instanceId", "one", "minMemoryMb", "unused")));
        handler.handle(WebSocketMessage.request("3", "instance", "restart", Map.of("instanceId", "one")));
        verify(service).stop("one");
        verify(service).restart("one");
        verifyNoMoreInteractions(service);
    }

    /** 验证非请求消息和未知操作不会调度实例任务 */
    @Test
    void ignoresNonCommands(@TempDir Path root) {
        InstanceProcessService service = mock(InstanceProcessService.class);
        InstanceMessageHandler handler = handler(root, service);
        handler.handle(WebSocketMessage.event("instance", "stop", Map.of("instanceId", "one")));
        handler.handle(WebSocketMessage.request("test", "instance", "unknown", "invalid payload"));
        assertThrows(IllegalArgumentException.class,
            () -> handler.handle(WebSocketMessage.request("test", "instance", "start", Map.of("instanceId", " "))));
        assertThrows(IllegalArgumentException.class,
            () -> handler.handle(WebSocketMessage.request("test", "instance", "stop", Map.of("instanceId", 1))));
        verifyNoInteractions(service);
    }

    /**
     * 创建使用测试数据目录的实例消息处理器
     *
     * @param root 测试数据目录
     * @param service 模拟实例服务
     * @return 实例消息处理器
     */
    private static InstanceMessageHandler handler(Path root, InstanceProcessService service) {
        return new InstanceMessageHandler(JsonMapper.builder().build(), new InstanceRequestAdapter(root.toString()), service);
    }

    /**
     * 创建实例启动参数
     *
     * @param directory 实例目录
     * @param min 初始内存
     * @param max 最大内存
     * @param arguments 虚拟机参数
     * @param jar 核心文件名称
     * @return 实例启动参数
     */
    private static InstanceRequestDTO dto(String directory, long min, long max, List<String> arguments, String jar) {
        return new InstanceRequestDTO("one", javaPath().toString(), arguments, directory, min, max, jar);
    }

    /** 获取当前 Java 可执行文件路径 */
    private static Path javaPath() {
        String executable = System.getProperty("os.name").startsWith("Windows") ? "java.exe" : "java";
        return Path.of(System.getProperty("java.home"), "bin", executable);
    }
}
