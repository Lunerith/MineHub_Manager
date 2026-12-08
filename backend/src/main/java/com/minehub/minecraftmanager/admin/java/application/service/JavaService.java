package com.minehub.minecraftmanager.admin.java.application.service;

import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.minehub.minecraftmanager.admin.common.domain.enums.ResultCode;
import com.minehub.minecraftmanager.admin.common.domain.exception.BusinessException;
import com.minehub.minecraftmanager.admin.java.infrastructure.persistence.entity.JavaEntity;
import com.minehub.minecraftmanager.admin.java.infrastructure.persistence.mapper.JavaMapper;
import com.minehub.minecraftmanager.admin.java.interfaces.assembler.JavaAssembler;
import com.minehub.minecraftmanager.admin.java.interfaces.dto.JavaSaveDTO;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 定义 Java 基础服务
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Service
public class JavaService extends ServiceImpl<JavaMapper, JavaEntity> {

    /**
     * 根据 ID 查询 Java 环境
     *
     * @param id    Java 环境 ID
     * @return      Java 环境实体
     */
    public JavaEntity findById(Long id) {
        JavaEntity entity = getById(id);
        if (entity == null) throw new BusinessException(ResultCode.NOT_FOUND, "当前 Java 环境不存在");
        return entity;
    }

    /**
     * 查询 Java 环境列表
     *
     * @return 环境列表
     */
    public List<JavaEntity> findAll() {
        return list();
    }

    /**
     * 新增 Java 环境
     *
     * @param dto   Java 保存请求
     * @return      布尔值
     */
    public boolean create(JavaSaveDTO dto) {
        JavaEntity entity = JavaAssembler.toEntity(dto);
        return save(entity);
    }

    /**
     * 更新 Java 环境
     *
     * @param id    Java 环境 ID
     * @param dto   Java 保存请求
     * @return      布尔值
     */
    public boolean update(Long id, JavaSaveDTO dto) {
        JavaEntity entity = JavaAssembler.toEntity(dto);
        entity.setId(id);
        return updateById(entity);
    }

    /**
     * 删除 Java 环境记录
     *
     * @param id    Java 环境 ID
     * @return      布尔值
     */
    public boolean delete(Long id) {
        return removeById(id);
    }

    /**
     * 测试 Java 环境
     *
     * @param id                     环境 ID
     * @return                       布尔值
     * @throws InterruptedException  错误异常
     */
    public boolean test(Long id) throws InterruptedException {
        JavaEntity entity = findById(id);
        try {
            Process process = new ProcessBuilder(entity.getJavaPath(), "-version")
                .redirectOutput(ProcessBuilder.Redirect.DISCARD)
                .redirectError(ProcessBuilder.Redirect.DISCARD)
                .start();

            // 等待 Java 进程退出
            try {
                if (!process.waitFor(5, TimeUnit.SECONDS)) {
                    process.destroyForcibly();
                    return false;
                }

                return process.exitValue() == 0;
            } catch (InterruptedException exception) {
                process.destroyForcibly();
                throw exception;
            }
        } catch (IOException e) { return false; }
    }
}
