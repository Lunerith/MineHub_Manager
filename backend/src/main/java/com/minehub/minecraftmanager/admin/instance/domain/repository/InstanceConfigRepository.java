package com.minehub.minecraftmanager.admin.instance.domain.repository;

import com.minehub.minecraftmanager.admin.instance.domain.model.InstanceConfig;

import java.util.List;
import java.util.Optional;

/**
 * 定义单例服配置的持久化操作
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

public interface InstanceConfigRepository {

    /** 查询全部单例服配置 */
    List<InstanceConfig> findAllStandalone();

    /**
     * 按 ID 查询单例服配置
     *
     * @param id 实例 ID
     */
    Optional<InstanceConfig> findStandaloneById(Long id);

    /**
     * 锁定并查询单例服配置
     *
     * @param id 实例 ID
     */
    Optional<InstanceConfig> findStandaloneByIdForUpdate(Long id);

    /**
     * 新增单例服配置
     *
     * @param instanceConfig 单例服配置
     */
    InstanceConfig insert(InstanceConfig instanceConfig);

    /**
     * 更新单例服配置
     *
     * @param instanceConfig 单例服配置
     */
    boolean update(InstanceConfig instanceConfig);

    /**
     * 删除单例服配置
     *
     * @param id 实例 ID
     */
    boolean deleteStandaloneById(Long id);
}
