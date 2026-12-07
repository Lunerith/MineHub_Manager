package com.minehub.minecraftmanager.admin.common.infrastructure.persistence.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.time.Instant;

/**
 * 提供持久化实体的通用字段
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
public abstract class BaseEntity {

    // 实体雪花 ID
    @TableId(value = "ID", type = IdType.ASSIGN_ID)
    private Long id;

    // 创建时间
    @TableField(value = "CREATE_TIME", fill = FieldFill.INSERT)
    private Instant createTime;

    // 更新时间
    @TableField(value = "UPDATE_TIME", fill = FieldFill.INSERT_UPDATE)
    private Instant updateTime;
}
