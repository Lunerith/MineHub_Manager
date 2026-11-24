package com.minehub.minecraftmanager.admin.java.interfaces.vo;

import lombok.Data;

import java.time.Instant;

/**
 * 返回 Java 环境信息
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Data
public class JavaEnvironmentVO {

    private String id;             // Java 环境雪花 ID
    private String javaVersion;    // Java 完整版本
    private String executablePath; // Java 可执行文件绝对路径
    private Instant createTime;    // 创建时间
    private Instant updateTime;    // 更新时间
}
