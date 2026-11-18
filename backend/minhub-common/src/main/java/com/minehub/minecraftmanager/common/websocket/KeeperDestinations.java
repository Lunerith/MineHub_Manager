package com.minehub.minecraftmanager.common.websocket;

import lombok.experimental.UtilityClass;

/**
 * 定义 Admin 向 Keeper 发布消息的目的地
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@UtilityClass
public class KeeperDestinations {

    public static final String COMMANDS = "/topic/keeper";
}
