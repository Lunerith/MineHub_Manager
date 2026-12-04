package com.minehub.minecraftmanager.admin.instance.application.service;

import com.minehub.minecraftmanager.admin.common.domain.exception.BusinessException;
import com.minehub.minecraftmanager.admin.common.infrastructure.properties.MinehubProperties;
import com.minehub.minecraftmanager.admin.common.domain.enums.EnableStatus;
import com.minehub.minecraftmanager.admin.core.domain.enums.CoreType;
import com.minehub.minecraftmanager.admin.instance.domain.enums.InstanceRunStatus;
import com.minehub.minecraftmanager.admin.instance.domain.model.InstanceConfig;
import com.minehub.minecraftmanager.admin.instance.domain.repository.InstanceConfigRepository;
import com.minehub.minecraftmanager.admin.instance.infrastructure.process.MinecraftServerProcess;
import com.minehub.minecraftmanager.admin.instance.infrastructure.config.InstanceProcessConfig;
import com.minehub.minecraftmanager.admin.instance.interfaces.vo.InstanceLogVO;
import com.minehub.minecraftmanager.admin.common.interfaces.vo.WebSocketEnvelope;
import com.minehub.minecraftmanager.admin.instance.infrastructure.constants.InstanceWsConstants;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.core.task.TaskRejectedException;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import com.minehub.minecraftmanager.admin.instance.interfaces.vo.InstanceStatusEventVO;
import com.minehub.minecraftmanager.admin.java.application.service.JavaEnvironmentService;
import com.minehub.minecraftmanager.admin.java.domain.model.JavaEnvironmentInfo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.MockedConstruction;
import org.mockito.ArgumentCaptor;

import java.io.IOException;
import java.io.ByteArrayInputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 验证实例停止和运行状态查询
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

class InstanceLifecycleServiceTest {

    @TempDir
    Path root;

    private final InstanceConfigRepository repository = mock(InstanceConfigRepository.class);
    private final JavaEnvironmentService javaService = mock(JavaEnvironmentService.class);
    private final SimpMessagingTemplate messagingTemplate = mock(SimpMessagingTemplate.class);
    private final ThreadPoolTaskExecutor logExecutor = mock(ThreadPoolTaskExecutor.class);
    private InstanceLifecycleService service;

    /** 准备实例配置和启动文件 */
    @BeforeEach
    void setUp() throws IOException {
        Path directory = Files.createDirectory(root.resolve("instance"));
        Files.createFile(directory.resolve("server.jar"));
        Path javaExecutable = Files.createFile(root.resolve("java"));
        InstanceConfig config = mock(InstanceConfig.class);
        when(config.getId()).thenReturn(1L);
        when(config.getJavaEnvironmentId()).thenReturn(2L);
        when(config.getWorkingDirectory()).thenReturn("instance");
        when(config.getCoreName()).thenReturn("server.jar");
        when(config.getJvmArguments()).thenReturn(List.of());
        when(repository.findStandaloneById(1L)).thenReturn(Optional.of(config));
        when(javaService.findById(2L)).thenReturn(new JavaEnvironmentInfo(2L, "21", javaExecutable.toString(), null, null));
        doAnswer(invocation -> { ((Runnable) invocation.getArgument(0)).run(); return null; }).when(logExecutor).execute(any(Runnable.class));
        service = new InstanceLifecycleService(new MinehubProperties(root), new com.minehub.minecraftmanager.admin.instance.application.service.InstanceLogService(), messagingTemplate, javaService, logExecutor, repository);
    }

    /** 停止请求等待退出回调并保留超时信息 */
    @Test
    void stopsOnceAndWaitsForExit() throws IOException {
        AtomicReference<MinecraftServerProcess.Listener> listener = new AtomicReference<>();
        try (MockedConstruction<MinecraftServerProcess> processes = mockConstruction(MinecraftServerProcess.class,
            (process, context) -> listener.set((MinecraftServerProcess.Listener) context.arguments().get(3)))) {
            assertEquals(InstanceRunStatus.STOPPED, service.getRuntime(1L).status());
            service.start(1L);
            service.stop(1L);
            service.stop(1L);
            verify(processes.constructed().getFirst(), times(1)).stop();
            assertEquals(InstanceRunStatus.STOPPING, service.getRuntime(1L).status());
            listener.get().onStopTimeout();
            assertTrue(service.getRuntime(1L).stopTimedOut());
            listener.get().onExit(0);
            assertEquals(InstanceRunStatus.STOPPED, service.getRuntime(1L).status());
            assertEquals(0, service.getRuntime(1L).exitCode());
        }
    }

    /** 关服命令发送失败时保留运行状态 */
    @Test
    void keepsRunningWhenStopFails() throws IOException {
        try (MockedConstruction<MinecraftServerProcess> processes = mockConstruction(MinecraftServerProcess.class,
            (process, context) -> doThrow(new IOException("write failed")).when(process).stop())) {
            service.start(1L);
            assertThrows(BusinessException.class, () -> service.stop(1L));
            assertEquals(InstanceRunStatus.RUNNING, service.getRuntime(1L).status());
            assertEquals("发送关服命令失败", service.getRuntime(1L).errorMessage());
            assertFalse(service.getRuntime(1L).stopTimedOut());
        }
    }

    /** 拒绝停止未运行或不存在的实例 */
    @Test
    void rejectsStoppedAndMissingInstances() {
        assertThrows(BusinessException.class, () -> service.stop(1L));
        assertThrows(BusinessException.class, () -> service.stop(3L));
        assertThrows(BusinessException.class, () -> service.getRuntime(3L));
    }

    /** 推送队列拒绝日志时仍可从缓存读取 */
    @Test
    void retainsLogsWhenPushIsRejected() throws Exception {
        doThrow(new TaskRejectedException("full")).when(logExecutor).execute(any(Runnable.class));
        AtomicReference<MinecraftServerProcess.Listener> listener = new AtomicReference<>();
        try (MockedConstruction<MinecraftServerProcess> processes = mockConstruction(MinecraftServerProcess.class,
            (process, context) -> listener.set((MinecraftServerProcess.Listener) context.arguments().get(3)))) {
            service.start(1L);
            listener.get().onStreams(OutputStream.nullOutputStream(),
                new ByteArrayInputStream("cached".getBytes(StandardCharsets.UTF_8)), new ByteArrayInputStream(new byte[0]));
            long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(5);
            while (service.readLogs(1L, null, null).entries().isEmpty() && System.nanoTime() < deadline) Thread.sleep(10);
            assertEquals("cached", service.readLogs(1L, null, null).entries().getFirst().content());
        }
    }

    /** 重启等待旧进程正常退出并忽略旧回调 */
    @Test
    void restartsOnlyAfterExit() throws IOException {
        AtomicReference<MinecraftServerProcess.Listener> listener = new AtomicReference<>();
        try (MockedConstruction<MinecraftServerProcess> processes = mockConstruction(MinecraftServerProcess.class,
            (process, context) -> listener.set((MinecraftServerProcess.Listener) context.arguments().get(3)))) {
            service.start(1L);
            MinecraftServerProcess.Listener previous = listener.get();
            clearInvocations(repository);
            service.restart(1L);
            verify(repository, times(1)).findStandaloneById(1L);
            verify(processes.constructed().getFirst()).stop();
            assertEquals(1, processes.constructed().size());
            assertEquals(InstanceRunStatus.STOPPING, service.getRuntime(1L).status());
            previous.onStopTimeout();
            assertTrue(service.getRuntime(1L).stopTimedOut());
            previous.onExit(0);
            assertEquals(2, processes.constructed().size());
            assertEquals(InstanceRunStatus.RUNNING, service.getRuntime(1L).status());
            previous.onExit(1);
            previous.onStopTimeout();
            previous.onError("old error", new IOException("old error"));
            assertEquals(InstanceRunStatus.RUNNING, service.getRuntime(1L).status());
            assertFalse(service.getRuntime(1L).stopTimedOut());
            assertNull(service.getRuntime(1L).errorMessage());
        }
    }

    /** 重启期间关服异常或再次停止时不启动新进程 */
    @Test
    void cancelsRestartAfterFailureOrStop() {
        AtomicReference<MinecraftServerProcess.Listener> listener = new AtomicReference<>();
        try (MockedConstruction<MinecraftServerProcess> processes = mockConstruction(MinecraftServerProcess.class,
            (process, context) -> listener.set((MinecraftServerProcess.Listener) context.arguments().get(3)))) {
            service.start(1L);
            service.restart(1L);
            listener.get().onExit(1);
            assertEquals(InstanceRunStatus.FAILED, service.getRuntime(1L).status());
            assertEquals(1, processes.constructed().size());
            service.start(1L);
            service.restart(1L);
            service.stop(1L);
            listener.get().onExit(0);
            assertEquals(InstanceRunStatus.STOPPED, service.getRuntime(1L).status());
            assertEquals(2, processes.constructed().size());
        }
    }

    /** 仅向运行中的进程发送单行命令 */
    @Test
    void sendsCommandsToRunningProcess() throws IOException {
        try (MockedConstruction<MinecraftServerProcess> processes = mockConstruction(MinecraftServerProcess.class)) {
            assertThrows(BusinessException.class, () -> service.sendCommand(1L, "list"));
            service.start(1L);
            service.sendCommand(1L, "say hello");
            verify(processes.constructed().getFirst()).write("say hello");
            service.sendCommand(1L, "stop");
            verify(processes.constructed().getFirst()).stop();
            assertEquals(InstanceRunStatus.STOPPING, service.getRuntime(1L).status());
            assertThrows(BusinessException.class, () -> service.sendCommand(1L, "list"));
        }
    }

    /** 列表和详情使用运行状态并阻止删除运行中的实例 */
    @Test
    void sharesStatusAndProtectsRunningInstance() {
        InstanceConfig config = repository.findStandaloneById(1L).orElseThrow();
        when(config.getId()).thenReturn(1L);
        when(config.getCoreId()).thenReturn(3L);
        when(config.getCoreType()).thenReturn(CoreType.PAPER);
        when(config.getEnableWhitelist()).thenReturn(EnableStatus.DISABLED);
        when(config.getOnlineMode()).thenReturn(EnableStatus.ENABLED);
        when(repository.findAllStandalone()).thenReturn(List.of(config));
        JavaEnvironmentInfo javaEnvironment = javaService.findById(2L);
        when(javaService.findAll()).thenReturn(List.of(javaEnvironment));
        InstanceConfigService configService = new InstanceConfigService(null, new MinehubProperties(root), null, javaService, null, repository, service);
        try (MockedConstruction<MinecraftServerProcess> processes = mockConstruction(MinecraftServerProcess.class)) {
            service.start(1L);
            assertEquals(InstanceRunStatus.RUNNING.getCode(), configService.findAll().getFirst().runStatus());
            assertEquals(InstanceRunStatus.RUNNING.getCode(), configService.findById(1L).runStatus());
            assertThrows(BusinessException.class, () -> configService.delete(1L));
            verify(repository, never()).deleteStandaloneById(1L);
            assertTrue(Files.exists(root.resolve("instance/server.jar")));
        }
    }

    /** 状态消息推送实例状态并转发两种输出流 */
    @Test
    void publishesStatusAndProcessOutput() {
        AtomicReference<MinecraftServerProcess.Listener> listener = new AtomicReference<>();
        try (MockedConstruction<MinecraftServerProcess> processes = mockConstruction(MinecraftServerProcess.class,
            (process, context) -> listener.set((MinecraftServerProcess.Listener) context.arguments().get(3)))) {
            service.start(1L);
            listener.get().onStreams(OutputStream.nullOutputStream(),
                new ByteArrayInputStream("启动成功\n".getBytes(StandardCharsets.UTF_8)),
                new ByteArrayInputStream("警告\n".getBytes(StandardCharsets.UTF_8)));
            service.stop(1L);
            listener.get().onExit(0);
            ArgumentCaptor<WebSocketEnvelope> statuses = ArgumentCaptor.forClass(WebSocketEnvelope.class);
            verify(messagingTemplate, times(4)).convertAndSend(eq(InstanceWsConstants.INSTANCE_STATUS_DESTINATION), statuses.capture());
            assertEquals(List.of(1, 2, 3, 0), statuses.getAllValues().stream().map(envelope -> ((InstanceStatusEventVO) envelope.data()).runStatus()).toList());
            ArgumentCaptor<WebSocketEnvelope> logs = ArgumentCaptor.forClass(WebSocketEnvelope.class);
            verify(messagingTemplate, org.mockito.Mockito.timeout(5000).times(2)).convertAndSend(eq(InstanceWsConstants.INSTANCE_LOG_DESTINATION_TEMPLATE.formatted(1L)), logs.capture());
            assertEquals(java.util.Set.of("启动成功\n", "警告\n"), logs.getAllValues().stream().map(envelope -> ((InstanceLogVO) envelope.data()).content()).collect(java.util.stream.Collectors.toSet()));
        }
    }

    /** 启动前写入运行标记并在确认退出后清理 */
    @Test
    void tracksRunningMarker() throws IOException {
        AtomicReference<MinecraftServerProcess.Listener> listener = new AtomicReference<>();
        Path marker = root.resolve("instance").resolve(InstanceProcessConfig.RUNNING_MARKER_FILE);
        try (MockedConstruction<MinecraftServerProcess> processes = mockConstruction(MinecraftServerProcess.class,
            (process, context) -> {
                listener.set((MinecraftServerProcess.Listener) context.arguments().get(3));
                doAnswer(invocation -> {
                    assertTrue(Files.exists(marker));
                    return null;
                }).when(process).start();
            })) {
            service.start(1L);
            assertTrue(Files.exists(marker));
            service.stop(1L);
            listener.get().onExit(0);
            assertFalse(Files.exists(marker));
        }
    }

    /** 进程明确启动失败时清理本次运行标记 */
    @Test
    void removesMarkerAfterStartFailure() {
        try (MockedConstruction<MinecraftServerProcess> processes = mockConstruction(MinecraftServerProcess.class,
            (process, context) -> doThrow(new IOException("start failed")).when(process).start())) {
            assertThrows(BusinessException.class, () -> service.start(1L));
            assertEquals(InstanceRunStatus.FAILED, service.getRuntime(1L).status());
            assertFalse(Files.exists(root.resolve("instance").resolve(InstanceProcessConfig.RUNNING_MARKER_FILE)));
        }
    }

    /** 后端重启后标记为宕机并阻止启动和删除 */
    @Test
    void protectsInstanceWithLeftoverMarker() throws IOException {
        Path marker = root.resolve("instance").resolve(InstanceProcessConfig.RUNNING_MARKER_FILE);
        Files.writeString(marker, "previous run");
        InstanceLifecycleService recovered = new InstanceLifecycleService(new MinehubProperties(root), new com.minehub.minecraftmanager.admin.instance.application.service.InstanceLogService(), messagingTemplate, javaService, logExecutor, repository);
        InstanceConfigService configService = new InstanceConfigService(null, new MinehubProperties(root), null, javaService, null, repository, recovered);
        assertEquals(InstanceRunStatus.FAILED, recovered.getRuntime(1L).status());
        assertThrows(BusinessException.class, () -> recovered.start(1L));
        assertThrows(BusinessException.class, () -> configService.delete(1L));
        verify(repository, never()).deleteStandaloneById(1L);
        assertTrue(Files.exists(root.resolve("instance/server.jar")));
        assertEquals("previous run", Files.readString(marker));
    }

    /** 管理端关闭时安全关服并在实例锁外等待退出 */
    @Test
    void stopsProcessesDuringShutdown() throws Exception {
        AtomicReference<MinecraftServerProcess.Listener> listener = new AtomicReference<>();
        try (MockedConstruction<MinecraftServerProcess> processes = mockConstruction(MinecraftServerProcess.class,
            (process, context) -> {
                listener.set((MinecraftServerProcess.Listener) context.arguments().get(3));
                doAnswer(invocation -> {
                    Thread.ofVirtual().start(() -> listener.get().onExit(0));
                    return null;
                }).when(process).stop();
            })) {
            service.start(1L);
            CompletableFuture.runAsync(service::shutdown).get(5, TimeUnit.SECONDS);
            verify(processes.constructed().getFirst()).stop();
            assertEquals(InstanceRunStatus.STOPPED, service.getRuntime(1L).status());
            assertFalse(Files.exists(root.resolve("instance").resolve(InstanceProcessConfig.RUNNING_MARKER_FILE)));
            assertThrows(BusinessException.class, () -> service.start(1L));
        }
    }

    /** 列表读取状态不重复查库且不受随后删除记录影响 */
    @Test
    void readsListWithoutRecheckingEachInstance() {
        InstanceConfig config = repository.findStandaloneById(1L).orElseThrow();
        when(config.getCoreId()).thenReturn(3L);
        when(config.getCoreType()).thenReturn(CoreType.PAPER);
        when(config.getEnableWhitelist()).thenReturn(EnableStatus.DISABLED);
        when(config.getOnlineMode()).thenReturn(EnableStatus.ENABLED);
        when(repository.findAllStandalone()).thenReturn(List.of(config));
        when(repository.findStandaloneById(1L)).thenReturn(Optional.empty());
        clearInvocations(repository);
        InstanceConfigService configService = new InstanceConfigService(null, new MinehubProperties(root), null, javaService, null, repository, service);
        assertEquals(1, configService.findAll().size());
        verify(repository, never()).findStandaloneById(1L);
    }

    /** 重启结果不确定时标记为宕机并保留运行标记 */
    @Test
    void marksUnconfirmedRestartAsFailed() {
        AtomicReference<MinecraftServerProcess.Listener> listener = new AtomicReference<>();
        try (MockedConstruction<MinecraftServerProcess> processes = mockConstruction(MinecraftServerProcess.class,
            (process, context) -> {
                listener.set((MinecraftServerProcess.Listener) context.arguments().get(3));
                if (context.getCount() == 2) doThrow(new IllegalStateException("unconfirmed")).when(process).start();
            })) {
            service.start(1L);
            MinecraftServerProcess.Listener previous = listener.get();
            service.restart(1L);
            previous.onExit(0);
            assertEquals(InstanceRunStatus.FAILED, service.getRuntime(1L).status());
            assertTrue(Files.exists(root.resolve("instance").resolve(InstanceProcessConfig.RUNNING_MARKER_FILE)));
        }
    }

    /** 退出后标记清理失败时取消重启并标记为宕机 */
    @Test
    void cancelsRestartWhenMarkerCannotBeRemoved() throws IOException {
        AtomicReference<MinecraftServerProcess.Listener> listener = new AtomicReference<>();
        try (MockedConstruction<MinecraftServerProcess> processes = mockConstruction(MinecraftServerProcess.class,
            (process, context) -> listener.set((MinecraftServerProcess.Listener) context.arguments().get(3)))) {
            service.start(1L);
            service.restart(1L);
            Path marker = root.resolve("instance").resolve(InstanceProcessConfig.RUNNING_MARKER_FILE);
            Files.delete(marker);
            Files.createDirectory(marker);
            Files.writeString(marker.resolve("keep"), "block cleanup");
            listener.get().onExit(0);
            assertEquals(InstanceRunStatus.FAILED, service.getRuntime(1L).status());
            assertEquals(1, processes.constructed().size());
            assertTrue(Files.exists(marker.resolve("keep")));
        }
    }
}
