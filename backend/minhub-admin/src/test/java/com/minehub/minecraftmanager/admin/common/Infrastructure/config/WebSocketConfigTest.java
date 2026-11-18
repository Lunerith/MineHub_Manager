package com.minehub.minecraftmanager.admin.common.Infrastructure.config;

import com.minehub.minecraftmanager.common.websocket.KeeperDestinations;
import org.junit.jupiter.api.Test;
import org.springframework.messaging.Message;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.SimpMessageType;
import org.springframework.messaging.simp.config.ChannelRegistration;
import org.springframework.messaging.support.ExecutorSubscribableChannel;
import org.springframework.messaging.support.MessageBuilder;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 验证 Keeper 指令主题的客户端入站规则
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

class WebSocketConfigTest {

    /** 验证客户端可以订阅 Keeper 主题但无法向它发布 */
    @Test
    void reservesKeeperCommandsForServer() {
        ExecutorSubscribableChannel channel = new ExecutorSubscribableChannel();
        ChannelRegistration registration = new ChannelRegistration() {
            /**
             * 将入站拦截器安装到测试通道
             *
             * @param interceptors 入站拦截器
             */
            @Override
            public ChannelRegistration interceptors(org.springframework.messaging.support.ChannelInterceptor... interceptors) {
                for (var interceptor : interceptors) channel.addInterceptor(interceptor);
                return this;
            }
        };
        new WebSocketConfig(null).configureClientInboundChannel(registration);

        assertFalse(channel.send(frame(SimpMessageType.MESSAGE, KeeperDestinations.COMMANDS)));
        assertTrue(channel.send(frame(SimpMessageType.SUBSCRIBE, KeeperDestinations.COMMANDS)));
        assertTrue(channel.send(frame(SimpMessageType.MESSAGE, "/app/ping")));
    }

    /**
     * 创建入站消息
     *
     * @param type 消息类型
     * @param destination 目的地
     * @return 入站消息
     */
    private Message<byte[]> frame(SimpMessageType type, String destination) {
        var headers = SimpMessageHeaderAccessor.create(type);
        headers.setDestination(destination);
        return MessageBuilder.createMessage(new byte[0], headers.getMessageHeaders());
    }
}
