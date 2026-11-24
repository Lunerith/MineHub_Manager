package com.minehub.minecraftmanager.admin.instance.interfaces.controller;

import com.minehub.minecraftmanager.admin.common.Infrastructure.results.Result;
import com.minehub.minecraftmanager.admin.instance.application.service.InstanceConfigService;
import com.minehub.minecraftmanager.admin.instance.interfaces.assembler.InstanceConfigInterfaceAssembler;
import com.minehub.minecraftmanager.admin.instance.interfaces.dto.InstanceSaveDTO;
import com.minehub.minecraftmanager.admin.instance.interfaces.dto.InstanceCreateDTO;
import com.minehub.minecraftmanager.admin.instance.interfaces.vo.InstanceDetailVO;
import com.minehub.minecraftmanager.admin.instance.interfaces.vo.InstanceListVO;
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
 * 提供单例服配置的增删改查接口
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/instances")
public class InstanceConfigController {

    private final InstanceConfigService instanceConfigService;

    /** 查询全部单例服配置 */
    @GetMapping
    public Result<List<InstanceListVO>> findAll() {
        List<InstanceListVO> instances = instanceConfigService.findAll().stream()
                .map(InstanceConfigInterfaceAssembler::toListVO)
                .toList();
        return Result.success(instances);
    }

    /**
     * 按 ID 查询单例服配置
     *
     * @param id 实例 ID
     */
    @GetMapping("/{id}")
    public Result<InstanceDetailVO> findById(@PathVariable Long id) {
        return Result.success(InstanceConfigInterfaceAssembler.toDetailVO(instanceConfigService.findById(id)));
    }

    /**
     * 创建单例服配置
     *
     * @param dto 单例服配置请求
     */
    @PostMapping
    public Result<InstanceDetailVO> create(@Valid @RequestBody InstanceCreateDTO dto) {
        return Result.success(InstanceConfigInterfaceAssembler.toDetailVO(
                instanceConfigService.create(InstanceConfigInterfaceAssembler.toInput(dto), Long.valueOf(dto.getCoreId()),
                        Long.valueOf(dto.getJavaEnvironmentId()))
        ));
    }

    /**
     * 更新单例服配置
     *
     * @param id  实例 ID
     * @param dto 单例服配置请求
     */
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody InstanceSaveDTO dto) {
        instanceConfigService.update(id, InstanceConfigInterfaceAssembler.toInput(dto));
        return Result.success();
    }

    /**
     * 删除单例服配置
     *
     * @param id 实例 ID
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        instanceConfigService.delete(id);
        return Result.success();
    }
}
