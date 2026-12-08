package com.minehub.minecraftmanager.admin.java.infrastructure.persistence.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.minehub.minecraftmanager.admin.common.infrastructure.persistence.entity.BaseEntity;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

/**
 * 定义 Java 环境实体类
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@TableName("MC_JAVA")
public class JavaEntity extends BaseEntity {

    // Java 名称
    @TableField("JAVA_NAME")
    private String javaName;

    // Java 版本
    @TableField("JAVA_VERSION")
    private String javaVersion;

    // Java 路径
    @TableField("JAVA_PATH")
    private String javaPath;

    // Java 描述
    @TableField("JAVA_DESCRIPTION")
    private String javaDescription;

}
