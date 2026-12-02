package com.minehub.minecraftmanager.admin.instance.infrastructure.messaging;

import com.minehub.minecraftmanager.admin.instance.interfaces.vo.InstanceLogVO;
import com.minehub.minecraftmanager.admin.instance.interfaces.vo.InstanceStatusEventVO;
import org.junit.jupiter.api.Test;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;

/**
 * 验证实例事件消息目标和发送错误处理
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

class InstanceEventPublisherTest {

    /** 向实例主题发送日志并向公共主题发送状态 */
    @Test
    void publishesToExpectedDestinations() {
        SimpMessagingTemplate messaging = mock(SimpMessagingTemplate.class);
        InstanceEventPublisher publisher = new InstanceEventPublisher(messaging);
        try {
            InstanceLogVO log = InstanceLogVO.builder().instanceId("123").stream("stdout").content("ready\n").build();
            InstanceStatusEventVO status = InstanceStatusEventVO.builder().instanceId("123").runStatus(2).epoch(publisher.getEpoch()).version("1").build();
            publisher.publishLog(log);
            publisher.publishStatus(status);
            verify(messaging, timeout(5000)).convertAndSend("/topic/instances/123/logs", log);
            verify(messaging).convertAndSend("/topic/instances/status", status);
        } finally {
            publisher.shutdown();
        }
    }

    /** 状态消息发送失败不影响调用方 */
    @Test
    void handlesStatusSendFailure() {
        SimpMessagingTemplate messaging = mock(SimpMessagingTemplate.class);
        InstanceEventPublisher publisher = new InstanceEventPublisher(messaging);
        try {
            InstanceStatusEventVO status = InstanceStatusEventVO.builder().instanceId("123").runStatus(2).build();
            doThrow(new IllegalStateException("unavailable")).when(messaging).convertAndSend("/topic/instances/status", status);
            assertDoesNotThrow(() -> publisher.publishStatus(status));
        } finally {
            publisher.shutdown();
        }
    }
}
