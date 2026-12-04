package com.minehub.minecraftmanager.admin.instance.infrastructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

/**
 * 配置实例日志推送队列
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Configuration
public class InstanceLogPushConfig {

    /** 创建单线程有界的实例日志推送队列 */
    @Bean
    public ThreadPoolTaskExecutor instanceLogPushExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(1);
        executor.setMaxPoolSize(1);
        executor.setQueueCapacity(2048);
        executor.setThreadNamePrefix("instance-log-push-");
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(5);
        return executor;
    }
}
