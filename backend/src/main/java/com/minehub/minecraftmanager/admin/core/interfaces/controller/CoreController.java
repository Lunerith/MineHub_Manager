package com.minehub.minecraftmanager.admin.core.interfaces.controller;

import com.minehub.minecraftmanager.admin.common.interfaces.vo.Result;
import com.minehub.minecraftmanager.admin.core.application.service.CoreService;
import com.minehub.minecraftmanager.admin.core.infrastructure.persistence.entity.CoreEntity;
import com.minehub.minecraftmanager.admin.core.interfaces.assembler.CoreAssembler;
import com.minehub.minecraftmanager.admin.core.interfaces.dto.CoreSaveDTO;
import com.minehub.minecraftmanager.admin.core.interfaces.vo.CoreVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * 提供核心管理接口
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/cores")
public class CoreController {

    private final CoreService coreService;

    /**
     * 查询核心列表
     *
     * @return  核心详情列表
     */
    @GetMapping
    public Result<List<CoreVO>> findAll() {
        List<CoreVO> cores = coreService.findAll().stream().map(CoreAssembler::toVO).toList();
        return Result.success(cores);
    }

    /**
     * 根据 ID 查询核心详情
     *
     * @param id 核心 ID
     */
    @GetMapping("/{id}")
    public Result<CoreVO> findById(@PathVariable("id") Long id) {
        CoreEntity entity = coreService.findById(id);
        return Result.success(CoreAssembler.toVO(entity));
    }

    /**
     * 创建核心
     *
     * @param file          核心文件
     * @param dto           核心创建请求
     * @return              布尔值
     * @throws IOException  错误异常
     */
    @PostMapping
    public Result<Boolean> create(@RequestPart("file") MultipartFile file, @Valid @ModelAttribute CoreSaveDTO dto) throws IOException {
        return Result.success(coreService.create(file, dto));
    }

    /**
     * 更新核心信息
     *
     * @param id    核心 ID
     * @param dto   核心更新请求
     * @return      布尔值
     */
    @PutMapping("/{id}")
    public Result<Boolean> update(@PathVariable("id") Long id, @Valid @RequestBody CoreSaveDTO dto) {
        return Result.success(coreService.update(id, dto));
    }

    /**
     * 删除核心
     *
     * @param id            核心 ID
     * @return              布尔值
     * @throws IOException  错误异常
     */
    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable("id") Long id) throws IOException {
        return Result.success(coreService.delete(id));
    }

    /**
     * 下载核心
     *
     * @param id            核心 ID
     * @return              核心文件
     * @throws IOException  错误异常
     */
    @GetMapping("/download/{id}")
    public ResponseEntity<Resource> download(@PathVariable("id") Long id) throws IOException {
        Resource res =  coreService.download(id);
        ContentDisposition cd = ContentDisposition.attachment()
            .filename(res.getFilename(), StandardCharsets.UTF_8)
            .build();

        return ResponseEntity.ok()
            .contentType(MediaType.APPLICATION_OCTET_STREAM)
            .header(HttpHeaders.CONTENT_DISPOSITION, cd.toString())
            .body(res);
    }
}
