package com.minehub.minecraftmanager.admin.common.application.directory;

import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.file.Files;
import java.nio.file.Path;

/**
 * 提供应用数据根目录
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Component
@Getter
public class ApplicationDataDirectory {

    private final Path dataRoot;

    /**
     * 创建应用数据目录配置
     *
     * @param dataDir 应用数据根目录
     */
    public ApplicationDataDirectory(@Value("${minehub.data-dir}") String dataDir) {
        this.dataRoot = Path.of(dataDir).toAbsolutePath().normalize();
    }

    /**
     * 解析数据目录内的相对路径并检查符号链接
     *
     * @param relativePath 相对于数据根目录的路径
     */
    public Path resolve(Path relativePath) {
        if (relativePath.isAbsolute()) throw new IllegalArgumentException("必须使用相对路径");
        Path path = dataRoot.resolve(relativePath).normalize();
        if (!path.startsWith(dataRoot)) throw new IllegalArgumentException("路径超出数据目录");

        Path current = dataRoot;
        if (Files.isSymbolicLink(current)) throw new IllegalArgumentException("数据根目录不能是符号链接");
        for (Path part : dataRoot.relativize(path)) {
            current = current.resolve(part);
            if (Files.isSymbolicLink(current)) throw new IllegalArgumentException("数据目录内不能使用符号链接");
        }
        return path;
    }
}
