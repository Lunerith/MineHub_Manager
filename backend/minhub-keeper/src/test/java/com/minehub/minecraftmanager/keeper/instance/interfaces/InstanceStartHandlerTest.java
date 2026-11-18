package com.minehub.minecraftmanager.keeper.instance.interfaces;

import com.minehub.minecraftmanager.common.process.ProcessSpec;
import com.minehub.minecraftmanager.keeper.instance.application.InstanceProcessService;
import com.minehub.minecraftmanager.keeper.instance.infrastructure.converter.InstanceStartDTOConverter;
import com.minehub.minecraftmanager.keeper.instance.infrastructure.dto.InstanceStartDTO;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import com.minehub.minecraftmanager.keeper.instance.infrastructure.handler.InstanceStartHandler;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.ArgumentCaptor;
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
        Files.createFile(instance.resolve("server.jar"));
        InstanceProcessService service = mock(InstanceProcessService.class);
        InstanceStartHandler handler = new InstanceStartHandler(new InstanceStartDTOConverter(root.toString()), service);
        handler.start("one", dto("instance", 512, 1024, List.of("-Dexample=true"), "server.jar"));
        ArgumentCaptor<ProcessSpec> spec = ArgumentCaptor.forClass(ProcessSpec.class);
        verify(service).start(eq("one"), spec.capture());
        assertEquals(instance.toRealPath(), spec.getValue().workingDirectory());
        assertEquals(List.of(javaPath().toRealPath().toString(), "-Xms512M", "-Xmx1024M", "-Dexample=true", "-jar", "server.jar"), spec.getValue().command());
    }

    /** 验证非法配置不会交给进程服务 */
    @Test
    void rejectsInvalidConfig(@TempDir Path root, @TempDir Path outside) throws Exception {
        Path instance = Files.createDirectory(root.resolve("instance"));
        Files.createFile(instance.resolve("server.jar"));
        InstanceProcessService service = mock(InstanceProcessService.class);
        InstanceStartHandler handler = new InstanceStartHandler(new InstanceStartDTOConverter(root.toString()), service);
        assertThrows(IllegalArgumentException.class, () -> handler.start("one", dto(outside.toString(), 512, 1024, List.of(), "server.jar")));
        assertThrows(IllegalArgumentException.class, () -> handler.start("one", dto("instance", 1024, 512, List.of(), "server.jar")));
        assertThrows(IllegalArgumentException.class, () -> handler.start("one", dto("instance", 512, 1024, List.of("-Xmx2G"), "server.jar")));
        assertThrows(IllegalArgumentException.class, () -> handler.start("one", dto("instance", 512, 1024, List.of(), "../server.jar")));
        verifyNoInteractions(service);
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
    private static InstanceStartDTO dto(String directory, long min, long max, List<String> arguments, String jar) {
        return new InstanceStartDTO(javaPath().toString(), arguments, directory, min, max, jar);
    }

    /** 获取当前 Java 可执行文件路径 */
    private static Path javaPath() {
        String executable = System.getProperty("os.name").startsWith("Windows") ? "java.exe" : "java";
        return Path.of(System.getProperty("java.home"), "bin", executable);
    }
}
