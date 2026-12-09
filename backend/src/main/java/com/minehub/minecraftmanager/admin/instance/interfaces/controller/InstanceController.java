package com.minehub.minecraftmanager.admin.instance.interfaces.controller;

import com.minehub.minecraftmanager.admin.common.interfaces.vo.Result;
import com.minehub.minecraftmanager.admin.instance.application.service.InstanceService;
import com.minehub.minecraftmanager.admin.instance.interfaces.dto.InstanceCreateDTO;
import com.minehub.minecraftmanager.admin.instance.interfaces.dto.InstanceUpdateDTO;
import com.minehub.minecraftmanager.admin.instance.interfaces.vo.InstanceVO;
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

import java.io.IOException;
import java.util.List;

/**
 * 提供实例管理接口
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/instances")
public class InstanceController {

    private final InstanceService instanceService;  // 实例管理服务

    /**
     * 查询实例详情列表
     *
     * @return 实例详情列表
     */
    @GetMapping
    public Result<List<InstanceVO>> findAll() {
        return Result.success(instanceService.findAll());
    }

    /**
     * 根据 ID 查询实例详情
     *
     * @param id 实例 ID
     * @return 实例详情
     */
    @GetMapping("/{id}")
    public Result<InstanceVO> findById(@PathVariable("id") Long id) {
        return Result.success(instanceService.findById(id));
    }

    /**
     * 创建实例
     *
     * @param dto 创建实例请求
     * @return 是否创建成功
     * @throws IOException 文件创建失败
     */
    @PostMapping
    public Result<Boolean> create(@Valid @RequestBody InstanceCreateDTO dto) throws IOException {
        return Result.success(instanceService.create(dto));
    }

    /**
     * 更新实例配置
     *
     * @param id  实例 ID
     * @param dto 更新实例请求
     * @return 是否更新成功
     * @throws IOException 配置文件更新失败
     */
    @PutMapping("/{id}")
    public Result<Boolean> update(@PathVariable("id") Long id, @Valid @RequestBody InstanceUpdateDTO dto) throws IOException {
        return Result.success(instanceService.update(id, dto));
    }

    /**
     * 删除实例
     *
     * @param id 实例 ID
     * @return 是否删除成功
     * @throws IOException 实例目录清理失败
     */
    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable("id") Long id) throws IOException {
        return Result.success(instanceService.delete(id));
    }
}
