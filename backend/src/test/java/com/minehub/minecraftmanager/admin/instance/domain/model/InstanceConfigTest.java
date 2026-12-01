package com.minehub.minecraftmanager.admin.instance.domain.model;

import com.minehub.minecraftmanager.admin.common.domain.enums.EnableStatus;
import com.minehub.minecraftmanager.admin.common.domain.exception.BusinessException;
import com.minehub.minecraftmanager.admin.core.domain.enums.CoreType;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * 验证单例服配置的构建和业务约束
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

class InstanceConfigTest {

    /** 构建配置时保留内存与 JVM 参数约束 */
    @Test
    void validatesSettingsWhenBuilding() {
        assertThrows(BusinessException.class, () -> validBuilder().maxMemoryMb(512).build());
        assertThrows(BusinessException.class, () -> validBuilder().jvmArguments(List.of("-Xmx2G")).build());
        assertThrows(BusinessException.class, () -> validBuilder().coreName("../server.jar").build());
    }

    /** 构建配置时复制 JVM 参数 */
    @Test
    void copiesJvmArguments() {
        List<String> arguments = new ArrayList<>(List.of("-Dtest=true"));
        InstanceConfig config = validBuilder().jvmArguments(arguments).build();

        arguments.add("-Dother=true");
        assertEquals(List.of("-Dtest=true"), config.getJvmArguments());
    }

    /** 启用状态枚举负责校验编码 */
    @Test
    void validatesEnableStatusCodes() {
        assertEquals(EnableStatus.DISABLED, EnableStatus.findCode(0));
        assertEquals(EnableStatus.ENABLED, EnableStatus.findCode(1));
        assertThrows(BusinessException.class, () -> EnableStatus.findCode(null));
        assertThrows(BusinessException.class, () -> EnableStatus.findCode(2));
    }

    /** 准备有效的实例配置构建器 */
    private InstanceConfig.InstanceConfigBuilder validBuilder() {
        return InstanceConfig.builder()
                .name("test").coreId(1L).javaEnvironmentId(2L).gameVersion("1.21")
                .coreType(CoreType.PAPER).coreName("server.jar")
                .minMemoryMb(1024).maxMemoryMb(2048).jvmArguments(List.of()).port(25565).maxPlayers(20)
                .enableWhitelist(EnableStatus.DISABLED).onlineMode(EnableStatus.ENABLED);
    }
}
