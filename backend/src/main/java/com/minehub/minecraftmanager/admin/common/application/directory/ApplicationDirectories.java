package com.minehub.minecraftmanager.admin.common.application.directory;

import lombok.experimental.UtilityClass;

import java.nio.file.Path;

/**
 * 定义应用数据目录下的业务目录
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@UtilityClass
public class ApplicationDirectories {

    public final Path CORE = Path.of("core");
    public final Path INSTANCES = Path.of("instances");
}
