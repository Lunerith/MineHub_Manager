package com.minehub.minecraftmanager.admin.java.interfaces.controller;

import com.minehub.minecraftmanager.admin.common.interfaces.vo.Result;
import com.minehub.minecraftmanager.admin.java.application.service.JavaService;
import com.minehub.minecraftmanager.admin.java.interfaces.assembler.JavaAssembler;
import com.minehub.minecraftmanager.admin.java.interfaces.dto.JavaSaveDTO;
import com.minehub.minecraftmanager.admin.java.interfaces.vo.JavaVO;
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
 * 提供 Java 环境管理接口
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@RestController
@RequestMapping("/api/java")
@RequiredArgsConstructor
public class JavaController {

    private final JavaService javaService;

    /**
     * 查询 Java 环境列表
     *
     * @return  环境列表
     */
    @GetMapping
    public Result<List<JavaVO>> findAll() {
        List<JavaVO> environments = javaService.findAll().stream().map(JavaAssembler::toVO).toList();
        return Result.success(environments);
    }

    /**
     * 根据 ID 查询 Java 环境
     *
     * @param id Java 环境 ID
     */
    @GetMapping("/{id}")
    public Result<JavaVO> findById(@PathVariable("id") Long id) {
        return Result.success(JavaAssembler.toVO(javaService.findById(id)));
    }

    /**
     * 新增 Java 环境
     *
     * @param dto Java 保存请求
     */
    @PostMapping
    public Result<Boolean> create(@Valid @RequestBody JavaSaveDTO dto) {
        return Result.success(javaService.create(dto));
    }

    /**
     * 更新 Java 环境
     *
     * @param id  Java 环境 ID
     * @param dto Java 保存请求
     */
    @PutMapping("/{id}")
    public Result<Boolean> update(@PathVariable("id") Long id, @Valid @RequestBody JavaSaveDTO dto) {
        return Result.success(javaService.update(id, dto));
    }

    /**
     * 删除 Java 环境记录
     *
     * @param id Java 环境 ID
     */
    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable("id") Long id) {
        return Result.success(javaService.delete(id));
    }

    /**
     * 测试 Java 环境
     *
     * @param id Java 环境 ID
     */
    @PostMapping("/{id}/test")
    public Result<Boolean> test(@PathVariable("id") Long id) throws InterruptedException {
        return Result.success(javaService.test(id));
    }
}
