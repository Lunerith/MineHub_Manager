package com.minehub.minecraftmanager.admin.instance.infrastructure.persistence.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.Jackson3TypeHandler;
import com.minehub.minecraftmanager.admin.common.domain.enums.EnableStatus;
import com.minehub.minecraftmanager.admin.core.domain.enums.CoreType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.List;

/**
 * 映射单例及群组内 Minecraft 服务端配置表
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName(value = "MC_INSTANCE", autoResultMap = true)
public class InstanceEntity {

    // 实例雪花 ID
    @TableId("ID")
    private Long id;

    // 所属群组 ID, 单例服为空
    @TableField("GROUP_ID")
    private Long groupId;

    // 来源核心 ID
    @TableField("CORE_ID")
    private Long coreId;

    // Java 环境 ID
    @TableField("JAVA_ENVIRONMENT_ID")
    private Long javaEnvironmentId;

    // 实例名称
    @TableField("NAME")
    private String name;

    // 游戏版本
    @TableField("GAME_VERSION")
    private String gameVersion;

    // 服务端核心类型
    @TableField("CORE_TYPE")
    private CoreType coreType;

    // 服务端核心文件名称
    @TableField("CORE_NAME")
    private String coreName;

    // 实例工作目录相对路径
    @TableField("WORKING_DIRECTORY")
    private String workingDirectory;

    // 最小内存, 单位 MB
    @TableField("MIN_MEMORY_MB")
    private Integer minMemoryMb;

    // 最大内存, 单位 MB
    @TableField("MAX_MEMORY_MB")
    private Integer maxMemoryMb;

    // JVM 参数列表
    @TableField(value = "JVM_ARGUMENTS", typeHandler = Jackson3TypeHandler.class)
    private List<String> jvmArguments;

    // 服务端口
    @TableField("PORT")
    private Integer port;

    // 最大玩家数
    @TableField("MAX_PLAYERS")
    private Integer maxPlayers;

    // 白名单状态
    @TableField("ENABLE_WHITELIST")
    private EnableStatus enableWhitelist;

    // 正版验证状态
    @TableField("ONLINE_MODE")
    private EnableStatus onlineMode;

    // 创建时间
    @TableField(value = "CREATE_TIME", fill = FieldFill.INSERT)
    private Instant createTime;

    // 更新时间
    @TableField(value = "UPDATE_TIME", fill = FieldFill.INSERT_UPDATE)
    private Instant updateTime;
}
