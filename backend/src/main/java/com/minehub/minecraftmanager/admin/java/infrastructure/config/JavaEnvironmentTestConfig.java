package com.minehub.minecraftmanager.admin.java.infrastructure.config;

import lombok.experimental.UtilityClass;

import java.util.regex.Pattern;

/**
 * 定义 Java 环境测试配置
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@UtilityClass
public class JavaEnvironmentTestConfig {

    // 测试进程等待时间
    public final int TIMEOUT_SECONDS = 5;

    // 最多保留的进程输出字节数
    public final int MAX_OUTPUT_BYTES = 16 * 1024;

    // Java 版本输出匹配规则
    public final Pattern VERSION_PATTERN = Pattern.compile(
            "(?:java|openjdk) version \"([^\"]+)\"",
            Pattern.CASE_INSENSITIVE
    );
}
