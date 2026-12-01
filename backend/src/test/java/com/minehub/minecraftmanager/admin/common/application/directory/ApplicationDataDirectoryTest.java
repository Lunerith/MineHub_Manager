package com.minehub.minecraftmanager.admin.common.application.directory;

import com.minehub.minecraftmanager.admin.common.infrastructure.properties.MinehubProperties;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * 验证应用数据目录的路径边界
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

class ApplicationDataDirectoryTest {

    @TempDir
    Path root;

    /** 正常相对路径解析到数据目录内 */
    @Test
    void resolvesRelativePath() {
        ApplicationDataDirectory directory = new ApplicationDataDirectory(new MinehubProperties(root));
        assertEquals(root.resolve("core/test.jar"), directory.resolve(Path.of("core", "test.jar")));
    }

    /** 拒绝绝对路径和越过数据根目录的路径 */
    @Test
    void rejectsPathsOutsideRoot() {
        ApplicationDataDirectory directory = new ApplicationDataDirectory(new MinehubProperties(root));
        assertThrows(IllegalArgumentException.class, () -> directory.resolve(root.resolve("test.jar")));
        assertThrows(IllegalArgumentException.class, () -> directory.resolve(Path.of("..", "test.jar")));
    }
}
