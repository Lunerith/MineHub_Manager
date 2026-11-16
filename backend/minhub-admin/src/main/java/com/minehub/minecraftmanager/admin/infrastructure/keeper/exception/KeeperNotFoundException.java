package com.minehub.minecraftmanager.admin.infrastructure.keeper.exception;

/**
 * Keeper 不存在异常
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

public class KeeperNotFoundException extends RuntimeException {

    /** 创建 Keeper 不存在异常 */
    public KeeperNotFoundException() {
        super("Keeper 不存在");
    }
}
