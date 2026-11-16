package com.minehub.minecraftmanager.admin.infrastructure.keeper.repository;

import com.minehub.minecraftmanager.admin.domain.keeper.model.Keeper;
import com.minehub.minecraftmanager.admin.domain.keeper.model.KeeperCredential;
import com.minehub.minecraftmanager.admin.domain.keeper.repository.KeeperRepository;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.minehub.minecraftmanager.admin.infrastructure.keeper.entity.KeeperRow;
import com.minehub.minecraftmanager.admin.infrastructure.keeper.mapper.KeeperMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

/**
 * Keeper 仓储的 MyBatis 实现
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Repository
@RequiredArgsConstructor
public class MybatisKeeperRepository implements KeeperRepository {

    private final KeeperMapper mapper;

    /**
     * 根据 Keeper 标识查询
     *
     * @param id Keeper 标识
     */
    @Override
    public Optional<Keeper> findById(Long id) {
        return Optional.ofNullable(mapper.selectById(id)).map(this::toDomain);
    }

    /**
     * 锁定并查询 Keeper
     *
     * @param id Keeper 标识
     */
    @Override
    public Optional<Keeper> findByIdForUpdate(Long id) {
        return Optional.ofNullable(mapper.selectOne(Wrappers.<KeeperRow>lambdaQuery()
            .eq(KeeperRow::getId, id).last("FOR UPDATE"))).map(this::toDomain);
    }

    /**
     * 根据凭证标识查询 Keeper
     *
     * @param credentialId 凭证标识
     */
    @Override
    public Optional<Keeper> findByCredentialId(String credentialId) {
        return Optional.ofNullable(mapper.selectOne(Wrappers.<KeeperRow>lambdaQuery()
            .eq(KeeperRow::getCredentialId, credentialId))).map(this::toDomain);
    }

    /** 查询所有 Keeper */
    @Override
    public List<Keeper> findAll() {
        return mapper.selectList(Wrappers.<KeeperRow>lambdaQuery()
            .orderByAsc(KeeperRow::getCreateTime, KeeperRow::getId)).stream().map(this::toDomain).toList();
    }

    /**
     * 新增 Keeper
     *
     * @param keeper 待新增的 Keeper
     */
    @Override
    public void insert(Keeper keeper) {
        mapper.insert(toRow(keeper));
    }

    /**
     * 更新 Keeper 凭证状态
     *
     * @param keeper 待更新的 Keeper
     */
    @Override
    public void update(Keeper keeper) {
        KeeperCredential credential = keeper.getCredential();
        if (mapper.update(null, Wrappers.<KeeperRow>lambdaUpdate()
            .eq(KeeperRow::getId, keeper.getId())
            .set(KeeperRow::getCredentialId, credential == null ? null : credential.id())
            .set(KeeperRow::getCredentialHash, credential == null ? null : credential.hash())
            .set(KeeperRow::getUpdateTime, keeper.getUpdateTime())) != 1) {
            throw new IllegalStateException("Keeper 更新失败");
        }
    }

    /**
     * 将数据库记录转换为领域模型
     *
     * @param row Keeper 持久化数据
     */
    private Keeper toDomain(KeeperRow row) {
        KeeperCredential credential = row.getCredentialId() == null ? null
            : new KeeperCredential(row.getCredentialId(), row.getCredentialHash());
        return new Keeper(row.getId(), row.getName(), credential, row.getCreateTime(), row.getUpdateTime());
    }

    /**
     * 将领域模型转换为数据库记录
     *
     * @param keeper Keeper 领域模型
     */
    private KeeperRow toRow(Keeper keeper) {
        KeeperRow row = new KeeperRow();
        row.setId(keeper.getId());
        row.setName(keeper.getName());
        row.setCreateTime(keeper.getCreateTime());
        row.setUpdateTime(keeper.getUpdateTime());
        if (keeper.getCredential() != null) {
            row.setCredentialId(keeper.getCredential().id());
            row.setCredentialHash(keeper.getCredential().hash());
        }
        return row;
    }
}
