package com.minehub.minecraftmanager.admin.instance.interfaces.vo;

import com.minehub.minecraftmanager.admin.core.interfaces.vo.CoreVO;
import com.minehub.minecraftmanager.admin.java.interfaces.vo.JavaVO;
import lombok.Builder;

import java.time.Instant;
import java.util.List;

/**
 * 实例详情响应
 *
 * @param id                       实例 ID
 * @param instanceGroupId          所属群组实例 ID
 * @param instanceCoreId           核心 ID
 * @param instanceJavaId           Java 环境 ID
 * @param instanceName             实例名称
 * @param instanceWorkingDirectory 实例工作目录
 * @param instanceMinMemoryMb      最小内存 (MB)
 * @param instanceMaxMemoryMb      最大内存 (MB)
 * @param instanceJvmArguments    JVM 参数列表
 * @param instanceAddress         实例 IP 地址
 * @param instancePort            服务端口
 * @param instanceMaxPlayers      最大玩家数
 * @param instanceGameDifficulty      游戏难度
 * @param instanceGameMode        默认游戏模式
 * @param instanceWhitelistMode   白名单开关
 * @param instanceOnlineMode      正版验证开关
 * @param instanceStatus          实例状态编码
 * @param core                    关联的核心信息
 * @param java                    关联的 Java 信息
 * @param createTime              创建时间
 * @param updateTime              更新时间
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Builder
public record InstanceVO(
    String id,
    String instanceGroupId,
    String instanceCoreId,
    String instanceJavaId,
    String instanceName,
    String instanceWorkingDirectory,
    Integer instanceMinMemoryMb,
    Integer instanceMaxMemoryMb,
    List<String> instanceJvmArguments,
    String instanceAddress,
    Integer instancePort,
    Integer instanceMaxPlayers,
    String instanceGameDifficulty,
    String instanceGameMode,
    Integer instanceWhitelistMode,
    Integer instanceOnlineMode,
    Integer instanceStatus,
    CoreVO core,
    JavaVO java,
    Instant createTime,
    Instant updateTime
) {}
