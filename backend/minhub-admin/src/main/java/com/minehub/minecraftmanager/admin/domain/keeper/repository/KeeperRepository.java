package com.minehub.minecraftmanager.admin.domain.keeper.repository;

import com.minehub.minecraftmanager.admin.domain.keeper.model.Keeper;

import java.util.List;
import java.util.Optional;

/**
 * Keeper 聚合的持久化接口
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

public interface KeeperRepository {

    /**
     * 根据 Keeper 标识查询
     *
     * @param id Keeper 标识
     */
    Optional<Keeper> findById(Long id);

    /**
     * 根据当前凭证标识查询
     *
     * @param credentialId 凭证标识
     */
    Optional<Keeper> findByCredentialId(String credentialId);

    /** 查询所有 Keeper */
    List<Keeper> findAll();

    /**
     * 保存 Keeper 的完整状态, 包括清除已吊销的凭证
     *
     * @param keeper 待保存的 Keeper
     */
    void save(Keeper keeper);
}
