package com.minehub.minecraftmanager.admin.instance.interfaces.vo;

import lombok.Data;

import java.time.Instant;
import java.util.List;

/**
 * 返回单例服配置详情
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Data
public class InstanceDetailVO {

    private String id;                  // 实例雪花 ID
    private String coreId;              // 来源核心 ID
    private String javaEnvironmentId;    // Java 环境 ID
    private String javaVersion;         // Java 版本
    private String name;                // 实例名称
    private int type;                   // 实例类型编码
    private String gameVersion;         // 游戏版本
    private int coreType;               // 核心类型编码
    private String coreName;            // 服务端核心文件名称
    private String workingDirectory;    // 实例工作目录
    private int minMemoryMb;            // 最小内存, 单位 MB
    private int maxMemoryMb;            // 最大内存, 单位 MB
    private List<String> jvmArguments;  // JVM 参数列表
    private int port;                   // 服务端口
    private int maxPlayers;             // 最大玩家数
    private int enableWhitelist;        // 白名单状态编码
    private int onlineMode;             // 正版验证状态编码
    private int runStatus;              // 运行状态编码
    private Instant createTime;         // 创建时间
    private Instant updateTime;         // 更新时间
}
