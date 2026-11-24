package com.minehub.minecraftmanager.admin.common.application.storage;

import com.minehub.minecraftmanager.admin.common.domain.enums.FileType;
import com.minehub.minecraftmanager.admin.common.Infrastructure.properties.MinehubProperties;
import com.minehub.minecraftmanager.admin.common.application.directory.ApplicationDataDirectory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.MockedStatic;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

/**
 * 验证上传文件保存失败时的数据清理
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

class FileStorageServiceTest {

    @TempDir
    Path root;

    private FileStorageService service;

    /** 准备文件存储服务 */
    @BeforeEach
    void setUp() {
        MinehubProperties properties = new MinehubProperties(root);
        service = new FileStorageService(properties, new ApplicationDataDirectory(properties));
    }

    /** 写入失败时清理本次创建的文件 */
    @Test
    void removesFileWhenWritingFails() throws IOException {
        MultipartFile file = mock(MultipartFile.class);
        when(file.getOriginalFilename()).thenReturn("server.jar");
        when(file.getInputStream()).thenReturn(new InputStream() {
            /** 模拟上传流读取失败 */
            @Override
            public int read() throws IOException {
                throw new IOException("读取失败");
            }
        });

        assertThrows(IOException.class, () -> service.save(file, Path.of("core"), Set.of(FileType.JAR)));
        try (var files = Files.list(root.resolve("core"))) {
            assertFalse(files.findAny().isPresent());
        }
    }

    /** 目标文件已存在时保留原文件 */
    @Test
    void preservesExistingFileWhenCreationFails() throws IOException {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000001");
        Path target = Files.createDirectories(root.resolve("core")).resolve(id + ".jar");
        Files.writeString(target, "existing");
        MultipartFile file = new MockMultipartFile("file", "server.jar", null, new byte[]{1});

        try (MockedStatic<UUID> uuid = mockStatic(UUID.class)) {
            uuid.when(UUID::randomUUID).thenReturn(id);
            assertThrows(FileAlreadyExistsException.class, () -> service.save(file, Path.of("core"), Set.of(FileType.JAR)));
        }
        assertEquals("existing", Files.readString(target));
    }
}
