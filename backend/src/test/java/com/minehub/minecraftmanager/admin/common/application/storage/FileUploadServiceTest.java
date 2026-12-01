package com.minehub.minecraftmanager.admin.common.application.storage;

import com.minehub.minecraftmanager.admin.common.infrastructure.properties.MinehubProperties;
import com.minehub.minecraftmanager.admin.common.application.service.FileUploadService;
import com.minehub.minecraftmanager.admin.common.domain.enums.FileType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * 验证上传文件保存及失败时的数据清理
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

class FileUploadServiceTest {

    @TempDir
    Path root;

    private FileUploadService service;

    /** 准备文件存储服务 */
    @BeforeEach
    void setUp() {
        service = new FileUploadService(new MinehubProperties(root));
    }

    /** 保存文件时保留原文件名 */
    @Test
    void preservesOriginalFileName() throws IOException {
        MultipartFile file = new MockMultipartFile("file", "Server.JAR", null, new byte[]{1});

        Path path = service.save(file, Path.of("core"), Set.of(FileType.JAR));

        assertEquals(Path.of("core", "Server.JAR"), path);
        assertEquals(1, Files.readAllBytes(root.resolve(path))[0]);
    }

    /** 写入失败时清理本次创建的文件 */
    @Test
    void removesFileWhenWritingFails() throws IOException {
        MultipartFile file = mock(MultipartFile.class);
        when(file.getOriginalFilename()).thenReturn("server.jar");
        doThrow(new IOException("写入失败")).when(file).transferTo(any(Path.class));

        assertThrows(IOException.class, () -> service.save(file, Path.of("core"), Set.of(FileType.JAR)));
        try (var files = Files.list(root.resolve("core"))) {
            assertFalse(files.findAny().isPresent());
        }
    }

    /** 目标文件已存在时保留原文件 */
    @Test
    void preservesExistingFileWhenCreationFails() throws IOException {
        Path target = Files.createDirectories(root.resolve("core")).resolve("server.jar");
        Files.writeString(target, "existing");
        MultipartFile file = new MockMultipartFile("file", "server.jar", null, new byte[]{1});

        assertThrows(FileAlreadyExistsException.class, () -> service.save(file, Path.of("core"), Set.of(FileType.JAR)));
        assertEquals("existing", Files.readString(target));
    }
}
