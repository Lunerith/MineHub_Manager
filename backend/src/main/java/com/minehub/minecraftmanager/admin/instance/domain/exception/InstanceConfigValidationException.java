package com.minehub.minecraftmanager.admin.instance.domain.exception;

/**
 * 表示单例服配置违反领域规则
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

public class InstanceConfigValidationException extends RuntimeException {

    /** 创建单例服配置校验异常 */
    public InstanceConfigValidationException(String message) {
        super(message);
    }
}
