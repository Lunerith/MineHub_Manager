package com.minehub.minecraftmanager.admin.instance.interfaces.controller;

import com.minehub.minecraftmanager.admin.common.interfaces.vo.Result;
import com.minehub.minecraftmanager.admin.instance.application.service.InstanceConfigService;
import com.minehub.minecraftmanager.admin.instance.interfaces.vo.InstancePropertiesVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * 提供实例配置文件管理接口
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/instances/{id}/properties")
public class InstanceConfigController {

    private final InstanceConfigService instanceConfigService;  // 实例配置文件服务

    /**
     * 读取实例配置文件
     *
     * @param id    实例 ID
     * @return      配置项列表
     */
    @GetMapping
    public Result<List<InstancePropertiesVO>> read(@PathVariable("id") Long id) throws IOException {
        return Result.success(instanceConfigService.readServerProperties(id));
    }

    /**
     * 更新实例配置文件
     *
     * @param id        实例 ID
     * @param updates   需要更新的配置项
     * @return          操作结果
     */
    @PutMapping
    public Result<Void> update(@PathVariable("id") Long id, @RequestBody Map<String, String> updates) throws IOException {
        instanceConfigService.updateServerProperties(id, updates);
        return Result.success();
    }
}
