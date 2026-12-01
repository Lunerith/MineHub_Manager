package com.minehub.minecraftmanager.admin.java.application.service;

import com.minehub.minecraftmanager.admin.common.infrastructure.results.ResultCode;
import com.minehub.minecraftmanager.admin.common.domain.exception.BusinessException;
import com.minehub.minecraftmanager.admin.java.application.assembler.JavaEnvironmentAssembler;
import com.minehub.minecraftmanager.admin.java.domain.model.JavaEnvironmentInfo;
import com.minehub.minecraftmanager.admin.java.domain.repository.JavaEnvironmentRepository;
import com.minehub.minecraftmanager.admin.java.interfaces.dto.JavaEnvironmentSaveDTO;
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

    private final JavaEnvironmentAssembler javaEnvironmentAssembler;
    private final JavaEnvironmentRepository javaEnvironmentRepository;

    /** 查询全部 Java 环境 */
    public List<JavaEnvironmentInfo> findAll() {
        return javaEnvironmentRepository.findAll();
    }

    /**
     * 按 ID 查询 Java 环境
     *
     * @param id Java 环境 ID
     */
    public JavaEnvironmentInfo findById(Long id) {
        return javaEnvironmentRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ResultCode.NOT_FOUND, "Java 环境不存在"));
    }

    /**
     * 创建 Java 环境
     *
     * @param dto Java 环境保存请求
     */
    public JavaEnvironmentInfo create(JavaEnvironmentSaveDTO dto) {
        return javaEnvironmentRepository.insert(javaEnvironmentAssembler.toDomain(dto, null));
    }

    /**
     * 更新 Java 环境
     *
     * @param id  Java 环境 ID
     * @param dto Java 环境保存请求
     */
    public void update(Long id, JavaEnvironmentSaveDTO dto) {
        JavaEnvironmentInfo existing = findById(id);
        JavaEnvironmentInfo updated = javaEnvironmentAssembler.toDomain(dto, existing);
        if (!javaEnvironmentRepository.update(updated)) throw new BusinessException(ResultCode.NOT_FOUND, "Java 环境不存在");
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
