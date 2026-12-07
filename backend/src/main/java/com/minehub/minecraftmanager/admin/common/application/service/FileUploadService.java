package com.minehub.minecraftmanager.admin.common.application.service;

import com.minehub.minecraftmanager.admin.common.domain.enums.FileType;
import com.minehub.minecraftmanager.admin.common.infrastructure.properties.MinehubProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Set;

/**
 * 定义 MineHub 项目上传服务
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Service
@RequiredArgsConstructor
public class FileUploadService {

    private final MinehubProperties properties;

    /**
     * 上传文件
     *
     * @param file              上传文件
     * @param relativeDirectory 相对于数据根目录的目标目录
     * @param allowedTypes      业务允许的文件类型
     */
    public Path upload(MultipartFile file, Path relativeDirectory, Set<FileType> allowedTypes) throws IOException {
        String originalName = file.getOriginalFilename();
        if (originalName == null || originalName.isBlank() || originalName.contains("/") || originalName.contains("\\")) {
            throw new IllegalArgumentException("上传文件名无效");
        }

        int dot = originalName.lastIndexOf('.');
        String extension = dot > 0 ? originalName.substring(dot).toLowerCase(Locale.ROOT) : "";
        if (allowedTypes.stream().noneMatch(type -> type.getExtension().equals(extension))) {
            throw new IllegalArgumentException("不支持的文件类型");
        }

        Path directory = properties.dataRoot().resolve(relativeDirectory);
        Files.createDirectories(directory);
        Path relativePath = relativeDirectory.resolve(originalName);
        Path target = properties.dataRoot().resolve(relativePath);

        Files.createFile(target);
        try { file.transferTo(target); }
        catch (IOException | RuntimeException exception) {
            try { Files.deleteIfExists(target); }
            catch (IOException cleanupException) { exception.addSuppressed(cleanupException); }
            throw exception;
        }
        return relativePath.normalize();
    }

    /**
     * 删除文件
     *
     * @param relativePath 相对于数据根目录的文件路径
     */
    public void delete(Path relativePath) throws IOException {
        Path target = properties.dataRoot().resolve(relativePath);
        if (target.equals(properties.dataRoot()) || Files.isDirectory(target)) throw new IllegalArgumentException("只能删除文件");
        Files.deleteIfExists(target);
    }
}
