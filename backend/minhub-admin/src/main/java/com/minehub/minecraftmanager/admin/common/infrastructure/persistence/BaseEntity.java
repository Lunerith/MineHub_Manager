package com.minehub.minecraftmanager.admin.common.infrastructure.persistence;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

/**
 * 定义持久化对象共用的主键和审计字段
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Getter
@Setter
public abstract class BaseEntity {

    // 主键
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    // 创建时间
    @TableField(fill = FieldFill.INSERT, updateStrategy = FieldStrategy.NEVER)
    private Instant createdAt;

    // 更新时间
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Instant updatedAt;
}
