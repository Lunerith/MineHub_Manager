package com.minehub.minecraftmanager.admin;

import com.minehub.minecraftmanager.admin.common.Infrastructure.properties.MinehubProperties;
import org.springframework.boot.Banner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

/**
 * 启动管理端后端服务
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@SpringBootApplication
@EnableConfigurationProperties(MinehubProperties.class)
public class AdminApplication {

    /**
     * 启动管理端服务
     *
     * @param args 启动参数
     */
    public static void main(String[] args) {
        SpringApplication application = new SpringApplication(AdminApplication.class);
        application.setBannerMode(Banner.Mode.OFF);
        application.run(args);
    }
}
