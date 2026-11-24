package com.minehub.minecraftmanager.admin.instance.application.output;

import com.minehub.minecraftmanager.admin.instance.domain.enums.InstanceRunStatus;
import com.minehub.minecraftmanager.admin.instance.domain.model.InstanceConfig;

/**
 * 承载单例服配置查询结果及当前运行信息
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

public record InstanceConfigOutput(InstanceConfig config, InstanceRunStatus runStatus, String workingDirectory, String javaVersion) {}
