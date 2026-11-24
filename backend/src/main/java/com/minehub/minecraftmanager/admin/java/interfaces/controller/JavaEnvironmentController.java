package com.minehub.minecraftmanager.admin.java.interfaces.controller;

import com.minehub.minecraftmanager.admin.common.Infrastructure.results.Result;
import com.minehub.minecraftmanager.admin.java.application.service.JavaEnvironmentService;
import com.minehub.minecraftmanager.admin.java.interfaces.assembler.JavaEnvironmentInterfaceAssembler;
import com.minehub.minecraftmanager.admin.java.interfaces.dto.JavaEnvironmentSaveDTO;
import com.minehub.minecraftmanager.admin.java.interfaces.vo.JavaEnvironmentVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 提供 Java 环境信息的增删改查接口
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/java-environments")
public class JavaEnvironmentController {

    private final JavaEnvironmentService javaEnvironmentService;

    /** 查询全部 Java 环境 */
    @GetMapping
    public Result<List<JavaEnvironmentVO>> findAll() {
        return Result.success(javaEnvironmentService.findAll().stream().map(JavaEnvironmentInterfaceAssembler::toVO).toList());
    }

    /**
     * 按 ID 查询 Java 环境
     *
     * @param id Java 环境 ID
     */
    @GetMapping("/{id}")
    public Result<JavaEnvironmentVO> findById(@PathVariable Long id) {
        return Result.success(JavaEnvironmentInterfaceAssembler.toVO(javaEnvironmentService.findById(id)));
    }

    /**
     * 创建 Java 环境
     *
     * @param dto Java 环境保存请求
     */
    @PostMapping
    public Result<JavaEnvironmentVO> create(@Valid @RequestBody JavaEnvironmentSaveDTO dto) {
        return Result.success(JavaEnvironmentInterfaceAssembler.toVO(
                javaEnvironmentService.create(JavaEnvironmentInterfaceAssembler.toEntity(dto))
        ));
    }

    /**
     * 更新 Java 环境
     *
     * @param id  Java 环境 ID
     * @param dto Java 环境保存请求
     */
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody JavaEnvironmentSaveDTO dto) {
        javaEnvironmentService.update(id, JavaEnvironmentInterfaceAssembler.toEntity(dto));
        return Result.success();
    }

    /**
     * 删除 Java 环境
     *
     * @param id Java 环境 ID
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        javaEnvironmentService.delete(id);
        return Result.success();
    }
}
