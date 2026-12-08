package com.minehub.minecraftmanager.admin.core.infrastructure.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.minehub.minecraftmanager.admin.core.infrastructure.persistence.entity.CoreEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * 提供核心实体类数据库操作
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Mapper
public interface CoreMapper extends BaseMapper<CoreEntity> {}
