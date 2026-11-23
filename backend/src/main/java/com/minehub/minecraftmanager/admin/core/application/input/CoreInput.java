package com.minehub.minecraftmanager.admin.core.application.input;

/**
 * 承载用户填写的核心信息
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

public record CoreInput(String name, Integer coreType, String gameVersion, String description) {}
