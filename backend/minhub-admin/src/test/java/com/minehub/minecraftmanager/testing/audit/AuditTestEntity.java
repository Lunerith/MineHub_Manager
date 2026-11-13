package com.minehub.minecraftmanager.testing.audit;

import com.baomidou.mybatisplus.annotation.TableName;
import com.minehub.minecraftmanager.admin.common.infrastructure.persistence.BaseEntity;
import lombok.Getter;
import lombok.Setter;

/**
 * 定义审计持久化测试实体
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Getter
@Setter
@TableName("audit_check")
public class AuditTestEntity extends BaseEntity {
    // 测试名称
    private String name;
}
