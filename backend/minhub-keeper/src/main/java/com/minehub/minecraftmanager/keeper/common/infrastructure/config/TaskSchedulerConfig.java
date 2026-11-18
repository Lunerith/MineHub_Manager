package com.minehub.minecraftmanager.keeper.common.infrastructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;

/**
 * 配置 Keeper 任务调度器
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Configuration
public class TaskSchedulerConfig {

    /** 创建 Keeper 任务调度器 */
    @Bean
    public ThreadPoolTaskScheduler keeperTaskScheduler() {
        ThreadPoolTaskScheduler scheduler = new ThreadPoolTaskScheduler();
        scheduler.setPoolSize(2);
        scheduler.setThreadNamePrefix("keeper-scheduler-");
        return scheduler;
    }

}
