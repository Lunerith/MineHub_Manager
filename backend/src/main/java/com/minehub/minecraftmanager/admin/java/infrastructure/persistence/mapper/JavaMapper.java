package com.minehub.minecraftmanager.admin.java.infrastructure.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.minehub.minecraftmanager.admin.java.infrastructure.persistence.entity.JavaEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * 提供 Java 实体类数据库操作
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Mapper
public interface JavaMapper extends BaseMapper<JavaEntity> {}
