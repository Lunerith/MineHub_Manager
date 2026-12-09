package com.minehub.minecraftmanager.admin.instance.infrastructure.persistence.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.minehub.minecraftmanager.admin.common.domain.enums.EnableStatus;
import com.minehub.minecraftmanager.admin.common.infrastructure.persistence.entity.BaseEntity;
import com.minehub.minecraftmanager.admin.instance.domain.enums.InstanceGameDifficulty;
import com.minehub.minecraftmanager.admin.instance.domain.enums.InstanceGameMode;
import com.minehub.minecraftmanager.admin.instance.domain.enums.InstanceStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

/**
 * 定义实例实体类
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@TableName("MC_INSTANCE")
public class InstanceEntity extends BaseEntity {

    // 所属群组实例 ID
    @TableField("INSTANCE_GROUP_ID")
    private Long instanceGroupId;

    // 核心 ID
    @TableField("INSTANCE_CORE_ID")
    private Long instanceCoreId;

    // Java 环境 ID
    @TableField("INSTANCE_JAVA_ID")
    private Long instanceJavaId;

    // 实例名称
    @TableField("INSTANCE_NAME")
    private String instanceName;

    // 工作目录
    @TableField("INSTANCE_WORKING_DIRECTORY")
    private String instanceWorkingDirectory;

    // 最小内存 (MB)
    @TableField("INSTANCE_MIN_MEMORY_MB")
    private Integer instanceMinMemoryMb;

    // 最大内存 (MB)
    @TableField("INSTANCE_MAX_MEMORY_MB")
    private Integer instanceMaxMemoryMb;

    // JVM 参数 JSON
    @TableField("INSTANCE_JVM_ARGUMENTS")
    private String instanceJvmArguments;

    // 实例 IP 地址
    @TableField("INSTANCE_ADDRESS")
    private String instanceAddress;

    // 服务端口
    @TableField("INSTANCE_PORT")
    private Integer instancePort;

    // 最大玩家数
    @TableField("INSTANCE_MAX_PLAYERS")
    private Integer instanceMaxPlayers;

    // 游戏难度
    @TableField("INSTANCE_GAME_DIFFICULTY")
    private InstanceGameDifficulty instanceGameDifficulty;

    // 默认游戏模式
    @TableField("INSTANCE_GAME_MODE")
    private InstanceGameMode instanceGameMode;

    // 白名单状态
    @TableField("INSTANCE_WHITELIST_MODE")
    private EnableStatus instanceWhitelistMode;

    // 正版验证状态
    @TableField("INSTANCE_ONLINE_MODE")
    private EnableStatus instanceOnlineMode;

    // 实例运行状态
    @TableField("INSTANCE_STATUS")
    private InstanceStatus instanceStatus;
}
