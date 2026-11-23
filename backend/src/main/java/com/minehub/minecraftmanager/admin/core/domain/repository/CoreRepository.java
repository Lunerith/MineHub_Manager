package com.minehub.minecraftmanager.admin.core.domain.repository;

import com.minehub.minecraftmanager.admin.core.domain.model.CoreInfo;

import java.util.List;
import java.util.Optional;

/**
 * 定义核心信息持久化操作
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

public interface CoreRepository {

    /** 查询全部核心信息 */
    List<CoreInfo> findAll();

    /**
     * 按 ID 查询核心信息
     *
     * @param id 核心 ID
     */
    Optional<CoreInfo> findById(Long id);

    /**
     * 锁定并查询核心信息
     *
     * @param id 核心 ID
     */
    Optional<CoreInfo> findByIdForUpdate(Long id);

    /**
     * 新增核心信息
     *
     * @param core 核心信息
     */
    CoreInfo insert(CoreInfo core);

    /**
     * 更新核心信息
     *
     * @param core 核心信息
     */
    boolean update(CoreInfo core);

    /**
     * 删除核心信息
     *
     * @param id 核心 ID
     */
    boolean deleteById(Long id);
}
