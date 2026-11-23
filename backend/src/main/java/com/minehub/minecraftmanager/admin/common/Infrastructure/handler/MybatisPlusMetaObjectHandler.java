package com.minehub.minecraftmanager.admin.common.Infrastructure.handler;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import org.apache.ibatis.reflection.MetaObject;
import org.springframework.stereotype.Component;

import java.time.Instant;

/**
 * 处理 MyBatis-Plus 字段自动填充
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Component
public class MybatisPlusMetaObjectHandler implements MetaObjectHandler {

    /**
     * 插入时填充创建时间和更新时间
     *
     * @param metaObject 待填充的实体元对象
     */
    @Override
    public void insertFill(MetaObject metaObject) {
        Instant now = Instant.now();
        strictInsertFill(metaObject, "createTime", Instant.class, now);
        strictInsertFill(metaObject, "updateTime", Instant.class, now);
    }

    /**
     * 更新时填充更新时间
     *
     * @param metaObject 待填充的实体元对象
     */
    @Override
    public void updateFill(MetaObject metaObject) {
        strictUpdateFill(metaObject, "updateTime", Instant.class, Instant.now());
    }
}
