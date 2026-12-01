package com.minehub.minecraftmanager.admin.core.infrastructure.persistence.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.minehub.minecraftmanager.admin.core.domain.enums.CoreType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

/**
 * 映射 Minecraft 服务端核心信息表
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("MC_CORE")
public class CoreEntity {

    // 核心雪花 ID
    @TableId("ID")
    private Long id;

    // 核心名称
    @TableField("NAME")
    private String name;

    // 服务端核心类型
    @TableField("CORE_TYPE")
    private CoreType coreType;

    // Minecraft 游戏版本
    @TableField("GAME_VERSION")
    private String gameVersion;

    // 相对于应用数据目录的核心文件路径
    @TableField("FILE_PATH")
    private String filePath;

    // 核心备注
    @TableField(value = "DESCRIPTION", updateStrategy = FieldStrategy.ALWAYS)
    private String description;

    // 创建时间
    @TableField(value = "CREATE_TIME", fill = FieldFill.INSERT)
    private Instant createTime;

    // 更新时间
    @TableField(value = "UPDATE_TIME", fill = FieldFill.INSERT_UPDATE)
    private Instant updateTime;
}
