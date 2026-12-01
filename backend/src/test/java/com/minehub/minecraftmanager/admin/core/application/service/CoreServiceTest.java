package com.minehub.minecraftmanager.admin.core.application.service;

import com.minehub.minecraftmanager.admin.common.application.service.FileUploadService;
import com.minehub.minecraftmanager.admin.common.infrastructure.properties.MinehubProperties;
import com.minehub.minecraftmanager.admin.core.application.assembler.CoreAssembler;
import com.minehub.minecraftmanager.admin.core.domain.enums.CoreType;
import com.minehub.minecraftmanager.admin.core.domain.model.CoreInfo;
import com.minehub.minecraftmanager.admin.core.domain.repository.CoreRepository;
import com.minehub.minecraftmanager.admin.core.interfaces.dto.CoreSaveDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 验证核心文件和记录的管理
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

class CoreServiceTest {

    @TempDir
    Path root;

    private CoreRepository repository;
    private CoreService service;

    /** 准备核心记录和文件服务 */
    @BeforeEach
    void setUp() {
        repository = mock(CoreRepository.class);
        service = new CoreService(new CoreAssembler(), repository, new FileUploadService(new MinehubProperties(root)));
        when(repository.findById(1L)).thenReturn(Optional.of(new CoreInfo(
                1L, "test", CoreType.PAPER, "1.21", "core/test.jar", null, null, null)));
    }

    /** 创建核心记录失败时清理已上传文件 */
    @Test
    void cleansUploadedFileWhenInsertFails() {
        CoreSaveDTO dto = new CoreSaveDTO();
        dto.setName("test");
        dto.setCoreType(0);
        dto.setGameVersion("1.21");
        MockMultipartFile file = new MockMultipartFile("file", "test.jar", null, new byte[]{1});
        RuntimeException failure = new IllegalStateException("保存记录失败");
        when(repository.insert(any(CoreInfo.class))).thenThrow(failure);

        assertSame(failure, assertThrows(RuntimeException.class, () -> service.create(dto, file)));
        assertFalse(Files.exists(root.resolve("core/test.jar")));
    }

    /** 删除核心时同时删除文件和记录 */
    @Test
    void deletesCoreFileAndRecord() throws IOException {
        Path file = Files.createDirectories(root.resolve("core")).resolve("test.jar");
        Files.writeString(file, "core");
        when(repository.deleteById(1L)).thenReturn(true);

        service.delete(1L);

        assertFalse(Files.exists(file));
        verify(repository).deleteById(1L);
    }

    /** 文件删除失败时保留核心记录 */
    @Test
    void keepsRecordWhenFileDeletionFails() throws IOException {
        Files.createDirectories(root.resolve("core/test.jar"));

        assertThrows(IllegalArgumentException.class, () -> service.delete(1L));
        verify(repository, never()).deleteById(1L);
    }
}
