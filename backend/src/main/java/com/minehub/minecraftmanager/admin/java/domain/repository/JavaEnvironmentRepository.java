package com.minehub.minecraftmanager.admin.java.domain.repository;

import com.minehub.minecraftmanager.admin.java.domain.model.JavaEnvironmentInfo;

import java.util.List;
import java.util.Optional;

/**
 * 定义 Java 环境信息持久化操作
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

public interface JavaEnvironmentRepository {

    /** 查询全部 Java 环境 */
    List<JavaEnvironmentInfo> findAll();

    /**
     * 按 ID 查询 Java 环境
     *
     * @param id Java 环境 ID
     */
    Optional<JavaEnvironmentInfo> findById(Long id);

    /**
     * 新增 Java 环境
     *
     * @param environment Java 环境信息
     */
    JavaEnvironmentInfo insert(JavaEnvironmentInfo environment);

    /**
     * 更新 Java 环境
     *
     * @param environment Java 环境信息
     */
    boolean update(JavaEnvironmentInfo environment);

    /**
     * 按 ID 删除 Java 环境
     *
     * @param id Java 环境 ID
     */
    boolean deleteById(Long id);
}
