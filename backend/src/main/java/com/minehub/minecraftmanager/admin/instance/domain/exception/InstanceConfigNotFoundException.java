package com.minehub.minecraftmanager.admin.instance.domain.exception;

/**
 * 表示单例服配置不存在
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

public class InstanceConfigNotFoundException extends RuntimeException {

    /** 创建单例服配置不存在异常 */
    public InstanceConfigNotFoundException() {
        super("单例服配置不存在");
    }
}
