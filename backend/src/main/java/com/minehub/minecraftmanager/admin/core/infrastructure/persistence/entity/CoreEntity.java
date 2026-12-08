package com.minehub.minecraftmanager.admin.core.infrastructure.persistence.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.minehub.minecraftmanager.admin.common.infrastructure.persistence.entity.BaseEntity;
import com.minehub.minecraftmanager.admin.core.domain.enums.CoreType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

/**
 * 定义核心实体类
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@TableName("MC_CORE")
public class CoreEntity extends BaseEntity {

    // 核心名称
    @TableField("CORE_NAME")
    private String coreName;

    // 核心类型
    @TableField("CORE_TYPE")
    private CoreType coreType;

    // 核心支持的游戏版本
    @TableField("CORE_GAME_VERSION")
    private String coreGameVersion;

    // 核心路径
    @TableField("CORE_PATH")
    private String corePath;

    // 核心描述
    @TableField("CORE_DESCRIPTION")
    private String coreDescription;
}
