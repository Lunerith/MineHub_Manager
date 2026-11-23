package com.minehub.minecraftmanager.admin.instance.domain.exception;

/**
 * 表示单例服配置与已有数据冲突
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

public class InstanceConfigConflictException extends RuntimeException {

    /** 创建单例服配置冲突异常 */
    public InstanceConfigConflictException(String message) {
        super(message);
    }
}
