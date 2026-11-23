package com.minehub.minecraftmanager.admin.common.Infrastructure.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 定义上传文件支持的扩展名
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Getter
@RequiredArgsConstructor
public enum FileType {

    JAR(".jar"),
    ZIP(".zip");

    private final String extension;
}
