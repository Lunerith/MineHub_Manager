package com.minehub.minecraftmanager.admin.core.interfaces.controller;

import com.minehub.minecraftmanager.admin.common.infrastructure.results.Result;
import com.minehub.minecraftmanager.admin.core.application.service.CoreService;
import com.minehub.minecraftmanager.admin.core.interfaces.assembler.CoreInterfaceAssembler;
import com.minehub.minecraftmanager.admin.core.interfaces.dto.CoreSaveDTO;
import com.minehub.minecraftmanager.admin.core.interfaces.vo.CoreVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 提供服务端核心信息管理接口
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/cores")
public class CoreController {

    private final CoreService coreService;

    /** 查询全部核心信息 */
    @GetMapping
    public Result<List<CoreVO>> findAll() {
        return Result.success(coreService.findAll().stream().map(CoreInterfaceAssembler::toVO).toList());
    }

    /**
     * 按 ID 查询核心信息
     *
     * @param id 核心 ID
     */
    @GetMapping("/{id}")
    public Result<CoreVO> findById(@PathVariable Long id) {
        return Result.success(CoreInterfaceAssembler.toVO(coreService.findById(id)));
    }

    /**
     * 上传文件并创建核心信息
     *
     * @param dto 核心信息请求
     * @param file 核心文件
     */
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Result<CoreVO> create(@Valid @ModelAttribute CoreSaveDTO dto, @RequestParam("file") MultipartFile file) {
        return Result.success(CoreInterfaceAssembler.toVO(coreService.create(CoreInterfaceAssembler.toInput(dto), file)));
    }

    /**
     * 更新核心信息
     *
     * @param id 核心 ID
     * @param dto 核心信息请求
     */
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody CoreSaveDTO dto) {
        coreService.update(id, CoreInterfaceAssembler.toInput(dto));
        return Result.success();
    }

    /**
     * 删除核心信息
     *
     * @param id 核心 ID
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        coreService.delete(id);
        return Result.success();
    }
}
