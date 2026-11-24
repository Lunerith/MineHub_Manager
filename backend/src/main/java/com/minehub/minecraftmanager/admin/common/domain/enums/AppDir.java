package com.minehub.minecraftmanager.admin.common.domain.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 定义应用数据目录下的业务目录
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Getter
@RequiredArgsConstructor
public enum AppDir {

    CORE("core"),
    INSTANCES("instances");

    private final String directoryName;
}
