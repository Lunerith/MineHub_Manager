package com.minehub.minecraftmanager.admin.infrastructure.keeper.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.minehub.minecraftmanager.admin.infrastructure.keeper.entity.KeeperRow;
import org.apache.ibatis.annotations.Mapper;

/**
 * Keeper 数据访问
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Mapper
public interface KeeperMapper extends BaseMapper<KeeperRow> {
}
