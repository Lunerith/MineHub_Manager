package com.minehub.minecraftmanager.admin.java.infrastructure.persistence.repository;

import com.minehub.minecraftmanager.admin.java.infrastructure.persistence.entity.JavaEnvironmentEntity;
import com.minehub.minecraftmanager.admin.java.infrastructure.persistence.mapper.JavaEnvironmentMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 使用 MyBatis-Plus 持久化 Java 环境信息
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Repository
@RequiredArgsConstructor
public class JavaEnvironmentRepository {

    private final JavaEnvironmentMapper javaEnvironmentMapper;

    /** 查询全部 Java 环境 */
    public List<JavaEnvironmentEntity> findAll() {
        return javaEnvironmentMapper.selectList(null);
    }

    /**
     * 按 ID 查询 Java 环境
     *
     * @param id Java 环境 ID
     */
    public Optional<JavaEnvironmentEntity> findById(Long id) {
        return Optional.ofNullable(javaEnvironmentMapper.selectById(id));
    }

    /**
     * 锁定并查询 Java 环境
     *
     * @param id Java 环境 ID
     */
    public Optional<JavaEnvironmentEntity> findByIdForUpdate(Long id) {
        return Optional.ofNullable(javaEnvironmentMapper.selectForUpdate(id));
    }

    /**
     * 新增 Java 环境
     *
     * @param entity Java 环境信息
     */
    public JavaEnvironmentEntity insert(JavaEnvironmentEntity entity) {
        javaEnvironmentMapper.insert(entity);
        return entity;
    }

    /**
     * 更新 Java 环境
     *
     * @param entity Java 环境信息
     */
    public boolean update(JavaEnvironmentEntity entity) {
        return javaEnvironmentMapper.updateById(entity) > 0;
    }

    /**
     * 按 ID 删除 Java 环境
     *
     * @param id Java 环境 ID
     */
    public boolean deleteById(Long id) {
        return javaEnvironmentMapper.deleteById(id) > 0;
    }
}
