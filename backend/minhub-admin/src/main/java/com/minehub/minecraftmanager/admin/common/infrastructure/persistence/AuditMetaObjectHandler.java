package com.minehub.minecraftmanager.admin.common.infrastructure.persistence;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import org.apache.ibatis.reflection.MetaObject;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

/**
 * 填充持久化对象的审计时间
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Component
public class AuditMetaObjectHandler implements MetaObjectHandler {

    /**
     * 自动插入
     *
     * @param metaObject 对象
     */
    @Override
    public void insertFill(MetaObject metaObject) {
        Instant now = Instant.now().truncatedTo(ChronoUnit.MICROS);
        strictInsertFill(metaObject, "createdAt", Instant.class, now);
        strictInsertFill(metaObject, "updatedAt", Instant.class, now);
    }

    /**
     * 自动更新审计时间
     *
     * @param metaObject 对象
     */
    @Override
    public void updateFill(MetaObject metaObject) {
        if (metaObject.getOriginalObject() instanceof BaseEntity) {
            setFieldValByName("updatedAt", Instant.now().truncatedTo(ChronoUnit.MICROS), metaObject);
        }
    }
}
