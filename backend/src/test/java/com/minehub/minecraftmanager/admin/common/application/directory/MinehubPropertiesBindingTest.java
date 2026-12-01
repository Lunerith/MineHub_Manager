package com.minehub.minecraftmanager.admin.common.application.directory;

import com.minehub.minecraftmanager.admin.common.infrastructure.properties.MinehubProperties;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * 验证应用数据目录配置绑定
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@SpringBootTest(properties = "minehub.data-dir=./configured-data")
class MinehubPropertiesBindingTest {

    @Autowired
    private MinehubProperties properties;

    @Autowired
    private ApplicationDataDirectory directory;

    /** 配置值绑定到配置 Bean 并用于解析数据根目录 */
    @Test
    void bindsDataDirectory() {
        assertEquals(Path.of("configured-data"), properties.dataDir().normalize());
        assertEquals(Path.of("./configured-data").toAbsolutePath().normalize(), properties.dataRoot());
        assertEquals(properties.dataRoot().resolve("core"), directory.resolve(Path.of("core")));
    }
}
