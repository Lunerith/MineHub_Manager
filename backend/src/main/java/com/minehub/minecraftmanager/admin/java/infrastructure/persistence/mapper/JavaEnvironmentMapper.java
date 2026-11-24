package com.minehub.minecraftmanager.admin.java.infrastructure.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.minehub.minecraftmanager.admin.java.infrastructure.persistence.entity.JavaEnvironmentEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 提供 Java 环境信息表的基础持久化操作
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Mapper
public interface JavaEnvironmentMapper extends BaseMapper<JavaEnvironmentEntity> {

    /**
     * 锁定并查询 Java 环境
     *
     * @param id Java 环境 ID
     */
    @Select("SELECT * FROM MC_JAVA_ENVIRONMENT WHERE ID = #{id} FOR UPDATE")
    JavaEnvironmentEntity selectForUpdate(@Param("id") Long id);
}
