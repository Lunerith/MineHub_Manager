package com.minehub.minecraftmanager.admin.instance.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.minehub.minecraftmanager.admin.instance.domain.exception.InstanceConfigConflictException;
import com.minehub.minecraftmanager.admin.instance.domain.model.InstanceConfig;
import com.minehub.minecraftmanager.admin.instance.domain.repository.InstanceConfigRepository;
import com.minehub.minecraftmanager.admin.instance.infrastructure.adapter.InstanceConfigPersistenceAdapter;
import com.minehub.minecraftmanager.admin.instance.infrastructure.persistence.entity.InstanceEntity;
import com.minehub.minecraftmanager.admin.instance.infrastructure.persistence.mapper.InstanceMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 使用 MyBatis-Plus 持久化单例服配置
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Repository
@RequiredArgsConstructor
public class InstanceConfigRepositoryImpl implements InstanceConfigRepository {

    private final InstanceMapper instanceMapper;

    /** 查询全部单例服配置 */
    @Override
    public List<InstanceConfig> findAllStandalone() {
        List<InstanceEntity> entities = instanceMapper.selectList(Wrappers.<InstanceEntity>lambdaQuery().isNull(InstanceEntity::getGroupId));
        return entities.stream().map(InstanceConfigPersistenceAdapter::toDomain).toList();
    }

    /**
     * 按 ID 查询单例服配置
     *
     * @param id 实例 ID
     */
    @Override
    public Optional<InstanceConfig> findStandaloneById(Long id) {
        InstanceEntity entity = instanceMapper.selectOne(
                Wrappers.<InstanceEntity>lambdaQuery()
                        .eq(InstanceEntity::getId, id)
                        .isNull(InstanceEntity::getGroupId)
        );
        return Optional.ofNullable(entity).map(InstanceConfigPersistenceAdapter::toDomain);
    }

    /**
     * 锁定并查询单例服配置
     *
     * @param id 实例 ID
     */
    @Override
    public Optional<InstanceConfig> findStandaloneByIdForUpdate(Long id) {
        InstanceEntity entity = instanceMapper.selectOne(
                Wrappers.<InstanceEntity>lambdaQuery()
                        .eq(InstanceEntity::getId, id)
                        .isNull(InstanceEntity::getGroupId)
                        .last("FOR UPDATE")
        );
        return Optional.ofNullable(entity).map(InstanceConfigPersistenceAdapter::toDomain);
    }

    /**
     * 新增单例服配置
     *
     * @param instanceConfig 单例服配置
     */
    @Override
    public InstanceConfig insert(InstanceConfig instanceConfig) {
        InstanceEntity entity = InstanceConfigPersistenceAdapter.toEntity(instanceConfig);
        try {
            instanceMapper.insert(entity);
        } catch (DuplicateKeyException exception) {
            throw new InstanceConfigConflictException("实例名称或端口已被占用");
        }
        return InstanceConfigPersistenceAdapter.toDomain(entity);
    }

    /**
     * 更新单例服配置
     *
     * @param instanceConfig 单例服配置
     */
    @Override
    public boolean update(InstanceConfig instanceConfig) {
        InstanceEntity entity = InstanceConfigPersistenceAdapter.toEntity(instanceConfig);
        try {
            return instanceMapper.update(
                    entity,
                    Wrappers.<InstanceEntity>lambdaUpdate()
                            .eq(InstanceEntity::getId, instanceConfig.getId())
                            .isNull(InstanceEntity::getGroupId)
            ) > 0;
        } catch (DuplicateKeyException exception) {
            throw new InstanceConfigConflictException("实例名称或端口已被占用");
        }
    }

    /**
     * 删除单例服配置
     *
     * @param id 实例 ID
     */
    @Override
    public boolean deleteStandaloneById(Long id) {
        return instanceMapper.delete(
                Wrappers.<InstanceEntity>lambdaQuery()
                        .eq(InstanceEntity::getId, id)
                        .isNull(InstanceEntity::getGroupId)
        ) > 0;
    }

}
