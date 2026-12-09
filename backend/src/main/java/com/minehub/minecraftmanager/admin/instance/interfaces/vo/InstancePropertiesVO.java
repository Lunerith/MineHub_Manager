package com.minehub.minecraftmanager.admin.instance.interfaces.vo;

import java.util.List;

/**
 * 实例配置项响应
 *
 * @param key     配置项名称
 * @param value   配置项当前值
 * @param type    前端控件类型
 * @param options 固定选项列表
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

public record InstancePropertiesVO(
    String key,
    String value,
    String type,
    List<Option> options
) {

    /**
     * 配置项可选值
     *
     * @param value 配置文件中的值
     * @param label 选项显示名称
     */
    public record Option(
        String value,
        String label
    ) {}
}
