package com.minehub.minecraftmanager.admin.common.infrastructure.persistence;

import org.springframework.beans.factory.config.BeanFactoryPostProcessor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.env.Environment;

/**
 * 校验生产环境数据库凭据
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Configuration(proxyBeanMethods = false)
@Profile("prod")
public class ProductionDatabaseCredentials {

    /**
     * 在数据源初始化前检查数据库凭据
     *
     * @param environment 应用环境配置
     */
    @Bean
    static BeanFactoryPostProcessor validateDatabaseCredentials(Environment environment) {
        return beanFactory -> {
            for (String key : new String[]{"spring.datasource.username", "spring.datasource.password"}) {
                String value = environment.getProperty(key);
                if (value == null || value.isBlank() || value.contains("$"+"{")) {
                    throw new IllegalStateException("生产环境缺少有效配置: " + key);
                }
            }
        };
    }
}
