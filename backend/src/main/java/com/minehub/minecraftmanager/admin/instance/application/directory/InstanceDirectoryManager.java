package com.minehub.minecraftmanager.admin.instance.application.directory;

import com.minehub.minecraftmanager.admin.common.application.directory.ApplicationDataDirectory;
import com.minehub.minecraftmanager.admin.common.application.directory.ApplicationDirectories;
import com.minehub.minecraftmanager.admin.instance.domain.exception.InstanceConfigConflictException;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * 根据实例 ID 定位并创建工作目录
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Component
public class InstanceDirectoryManager {

    private final ApplicationDataDirectory dataDirectory;

    /**
     * 创建实例目录管理器
     *
     * @param dataDirectory 应用数据目录
     */
    public InstanceDirectoryManager(ApplicationDataDirectory dataDirectory) {
        this.dataDirectory = dataDirectory;
    }

    /**
     * 获取以实例 ID 命名的工作目录
     *
     * @param id 实例雪花 ID
     */
    public String workingDirectoryForId(Long id) {
        return dataDirectory.resolve(ApplicationDirectories.INSTANCES.resolve(id.toString())).toString();
    }

    /**
     * 创建以实例 ID 命名的工作目录
     *
     * @param id 实例雪花 ID
     */
    public void createWorkingDirectory(Long id) {
        try {
            Path relativeDirectory = ApplicationDirectories.INSTANCES.resolve(id.toString());
            Path directory = dataDirectory.resolve(relativeDirectory);
            Files.createDirectories(directory.getParent());
            dataDirectory.resolve(relativeDirectory);
            Files.createDirectory(directory);
        } catch (FileAlreadyExistsException exception) {
            throw new InstanceConfigConflictException("实例工作目录已存在");
        } catch (IOException exception) {
            throw new IllegalStateException("创建实例工作目录失败", exception);
        }
    }
}
