package com.minehub.minecraftmanager.admin.java.infrastructure.persistence.repository;

import com.minehub.minecraftmanager.admin.java.domain.model.JavaEnvironmentInfo;
import com.minehub.minecraftmanager.admin.java.domain.repository.JavaEnvironmentRepository;
import com.minehub.minecraftmanager.admin.java.infrastructure.adapter.JavaEnvironmentAdapter;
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
public class JavaEnvironmentRepositoryImpl implements JavaEnvironmentRepository {

    private final JavaEnvironmentMapper javaEnvironmentMapper;

    /** 查询全部 Java 环境 */
    @Override
    public List<JavaEnvironmentInfo> findAll() {
        return javaEnvironmentMapper.selectList(null).stream().map(JavaEnvironmentAdapter::toDomain).toList();
    }

    /**
     * 按 ID 查询 Java 环境
     *
     * @param id Java 环境 ID
     */
    @Override
    public Optional<JavaEnvironmentInfo> findById(Long id) {
        return Optional.ofNullable(javaEnvironmentMapper.selectById(id)).map(JavaEnvironmentAdapter::toDomain);
    }

    /**
     * 新增 Java 环境
     *
     * @param environment Java 环境信息
     */
    @Override
    public JavaEnvironmentInfo insert(JavaEnvironmentInfo environment) {
        JavaEnvironmentEntity entity = JavaEnvironmentAdapter.toEntity(environment);
        javaEnvironmentMapper.insert(entity);
        return JavaEnvironmentAdapter.toDomain(entity);
    }

    /**
     * 更新 Java 环境
     *
     * @param environment Java 环境信息
     */
    @Override
    public boolean update(JavaEnvironmentInfo environment) {
        return javaEnvironmentMapper.updateById(JavaEnvironmentAdapter.toEntity(environment)) > 0;
    }

    /**
     * 按 ID 删除 Java 环境
     *
     * @param id Java 环境 ID
     */
    @Override
    public boolean deleteById(Long id) {
        return javaEnvironmentMapper.deleteById(id) > 0;
    }
}
