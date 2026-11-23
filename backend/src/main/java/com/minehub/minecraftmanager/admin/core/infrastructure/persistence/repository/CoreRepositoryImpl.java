package com.minehub.minecraftmanager.admin.core.infrastructure.persistence.repository;

import com.minehub.minecraftmanager.admin.core.domain.model.CoreInfo;
import com.minehub.minecraftmanager.admin.core.domain.repository.CoreRepository;
import com.minehub.minecraftmanager.admin.core.infrastructure.adapter.CorePersistenceAdapter;
import com.minehub.minecraftmanager.admin.core.infrastructure.persistence.entity.CoreEntity;
import com.minehub.minecraftmanager.admin.core.infrastructure.persistence.mapper.CoreMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 使用 MyBatis-Plus 持久化核心信息
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Repository
@RequiredArgsConstructor
public class CoreRepositoryImpl implements CoreRepository {

    private final CoreMapper coreMapper;

    /** 查询全部核心信息 */
    @Override
    public List<CoreInfo> findAll() {
        return coreMapper.selectList(null).stream().map(CorePersistenceAdapter::toDomain).toList();
    }

    /**
     * 按 ID 查询核心信息
     *
     * @param id 核心 ID
     */
    @Override
    public Optional<CoreInfo> findById(Long id) {
        return Optional.ofNullable(coreMapper.selectById(id)).map(CorePersistenceAdapter::toDomain);
    }

    /**
     * 锁定并查询核心信息
     *
     * @param id 核心 ID
     */
    @Override
    public Optional<CoreInfo> findByIdForUpdate(Long id) {
        return Optional.ofNullable(coreMapper.selectForUpdate(id)).map(CorePersistenceAdapter::toDomain);
    }

    /**
     * 新增核心信息
     *
     * @param core 核心信息
     */
    @Override
    public CoreInfo insert(CoreInfo core) {
        CoreEntity entity = CorePersistenceAdapter.toEntity(core);
        coreMapper.insert(entity);
        return CorePersistenceAdapter.toDomain(entity);
    }

    /**
     * 更新核心信息
     *
     * @param core 核心信息
     */
    @Override
    public boolean update(CoreInfo core) {
        CoreEntity entity = CorePersistenceAdapter.toEntity(core);
        return coreMapper.updateById(entity) > 0;
    }

    /**
     * 删除核心信息
     *
     * @param id 核心 ID
     */
    @Override
    public boolean deleteById(Long id) {
        return coreMapper.deleteById(id) > 0;
    }

}
