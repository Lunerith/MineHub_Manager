package com.minehub.minecraftmanager.admin.java.infrastructure.persistence.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

/**
 * 映射 Java 环境信息表
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("MC_JAVA_ENVIRONMENT")
public class JavaEnvironmentEntity {

    // Java 环境雪花 ID
    @TableId("ID")
    private Long id;

    // Java 完整版本
    @TableField("JAVA_VERSION")
    private String javaVersion;

    // Java 可执行文件绝对路径
    @TableField("EXECUTABLE_PATH")
    private String executablePath;

    // 创建时间
    @TableField(value = "CREATE_TIME", fill = FieldFill.INSERT)
    private Instant createTime;

    // 更新时间
    @TableField(value = "UPDATE_TIME", fill = FieldFill.INSERT_UPDATE)
    private Instant updateTime;
}
