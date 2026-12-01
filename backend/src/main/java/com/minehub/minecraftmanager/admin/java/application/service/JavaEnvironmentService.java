package com.minehub.minecraftmanager.admin.java.application.service;

import com.minehub.minecraftmanager.admin.common.infrastructure.results.ResultCode;
import com.minehub.minecraftmanager.admin.common.domain.exception.BusinessException;
import com.minehub.minecraftmanager.admin.java.infrastructure.persistence.entity.JavaEnvironmentEntity;
import com.minehub.minecraftmanager.admin.java.infrastructure.persistence.repository.JavaEnvironmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.sql.SQLException;
import java.util.List;
import java.util.Locale;

/**
 * 编排 Java 环境信息的查询和维护流程
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Service
@RequiredArgsConstructor
public class JavaEnvironmentService {

    private final JavaEnvironmentRepository javaEnvironmentRepository;

    /** 查询全部 Java 环境 */
    public List<JavaEnvironmentEntity> findAll() {
        return javaEnvironmentRepository.findAll();
    }

    /**
     * 按 ID 查询 Java 环境
     *
     * @param id Java 环境 ID
     */
    public JavaEnvironmentEntity findById(Long id) {
        return javaEnvironmentRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ResultCode.NOT_FOUND, "Java 环境不存在"));
    }

    /**
     * 锁定并查询 Java 环境, 调用方需处于事务中
     *
     * @param id Java 环境 ID
     */
    public JavaEnvironmentEntity findByIdForUpdate(Long id) {
        return javaEnvironmentRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new BusinessException(ResultCode.NOT_FOUND, "Java 环境不存在"));
    }

    /**
     * 创建 Java 环境
     *
     * @param entity Java 环境信息
     */
    public JavaEnvironmentEntity create(JavaEnvironmentEntity entity) {
        return javaEnvironmentRepository.insert(entity);
    }

    /**
     * 更新 Java 环境
     *
     * @param id     Java 环境 ID
     * @param entity Java 环境信息
     */
    public void update(Long id, JavaEnvironmentEntity entity) {
        JavaEnvironmentEntity existing = findById(id);
        existing.setJavaVersion(entity.getJavaVersion());
        existing.setExecutablePath(entity.getExecutablePath());
        if (!javaEnvironmentRepository.update(existing)) throw new BusinessException(ResultCode.NOT_FOUND, "Java 环境不存在");
    }

    /**
     * 删除 Java 环境
     *
     * @param id Java 环境 ID
     */
    public void delete(Long id) {
        try {
            if (!javaEnvironmentRepository.deleteById(id)) throw new BusinessException(ResultCode.NOT_FOUND, "Java 环境不存在");
        } catch (DataIntegrityViolationException exception) {
            Throwable cause = exception;
            while (cause != null) {
                if (cause instanceof SQLException sqlException && "23503".equals(sqlException.getSQLState())
                        && sqlException.getMessage() != null
                        && sqlException.getMessage().toUpperCase(Locale.ROOT).contains("FK_MC_INSTANCE_JAVA_ENVIRONMENT")) {
                    throw new BusinessException(ResultCode.CONFLICT, "Java 环境已被实例引用");
                }
                cause = cause.getCause();
            }
            throw exception;
        }
    }
}
