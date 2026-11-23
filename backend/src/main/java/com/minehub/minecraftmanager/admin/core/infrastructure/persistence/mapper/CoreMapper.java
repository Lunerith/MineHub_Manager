package com.minehub.minecraftmanager.admin.core.infrastructure.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.minehub.minecraftmanager.admin.core.infrastructure.persistence.entity.CoreEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 提供 Minecraft 服务端核心信息表的基础持久化操作
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Mapper
public interface CoreMapper extends BaseMapper<CoreEntity> {

    /**
     * 锁定并查询核心信息
     *
     * @param id 核心 ID
     */
    @Select("SELECT * FROM MC_CORE WHERE ID = #{id} FOR UPDATE")
    CoreEntity selectForUpdate(@Param("id") Long id);
}
