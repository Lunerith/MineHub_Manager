package com.minehub.minecraftmanager.admin.instance.infrastructure.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.minehub.minecraftmanager.admin.instance.infrastructure.persistence.entity.InstanceEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * 提供 Minecraft 服务端配置表的基础持久化操作
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Mapper
public interface InstanceMapper extends BaseMapper<InstanceEntity> {}
