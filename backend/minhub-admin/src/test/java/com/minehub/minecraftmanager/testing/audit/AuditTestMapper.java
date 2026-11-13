package com.minehub.minecraftmanager.testing.audit;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * 提供审计持久化测试的数据访问接口
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Mapper
public interface AuditTestMapper extends BaseMapper<AuditTestEntity> {
}
