package com.minehub.minecraftmanager.admin.common.interfaces.utils;

import lombok.experimental.UtilityClass;

/**
 * 转换接口中使用的字符串 ID
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@UtilityClass
public class IdConverter {

    /**
     * 将 ID 转换为字符串
     *
     * @param id 数字 ID
     */
    public static String toString(Long id) {
        return id == null ? null : id.toString();
    }

    /**
     * 将字符串转换为 ID
     *
     * @param id 字符串 ID
     */
    public static Long toLong(String id) {
        return id == null ? null : Long.valueOf(id);
    }
}
