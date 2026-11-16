package com.minehub.minecraftmanager.keeper;

import org.springframework.boot.Banner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 启动守护进程
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@SpringBootApplication
public class KeeperApplication {

    /**
     * 启动守护进程
     *
     * @param args 启动参数
     */
    public static void main(String[] args) {
        SpringApplication application = new SpringApplication(KeeperApplication.class);
        application.setBannerMode(Banner.Mode.OFF);
        application.run(args);
    }
}
