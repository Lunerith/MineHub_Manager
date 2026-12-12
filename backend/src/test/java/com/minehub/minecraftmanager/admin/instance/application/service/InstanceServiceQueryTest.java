package com.minehub.minecraftmanager.admin.instance.application.service;

import com.minehub.minecraftmanager.admin.common.domain.exception.BusinessException;
import com.minehub.minecraftmanager.admin.common.domain.enums.EnableStatus;
import com.minehub.minecraftmanager.admin.common.infrastructure.properties.MinehubProperties;
import com.minehub.minecraftmanager.admin.core.domain.enums.CoreType;
import com.minehub.minecraftmanager.admin.instance.domain.enums.InstanceGameDifficulty;
import com.minehub.minecraftmanager.admin.instance.domain.enums.InstanceGameMode;
import com.minehub.minecraftmanager.admin.instance.domain.enums.InstanceStatus;
import com.minehub.minecraftmanager.admin.instance.infrastructure.persistence.entity.InstanceEntity;
import com.minehub.minecraftmanager.admin.instance.infrastructure.persistence.mapper.InstanceMapper;
import com.minehub.minecraftmanager.admin.instance.interfaces.vo.InstanceVO;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import org.mybatis.spring.SqlSessionTemplate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 验证实例详情查询及关联数据
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@SpringBootTest
@Transactional
class InstanceServiceQueryTest {

    @Autowired
    private InstanceService instanceService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private SqlSessionTemplate sqlSessionTemplate;

    @Autowired
    private InstanceMapper instanceMapper;

    /** 验证实例列表和关联数据查询 */
    @Test
    void findDetails() {
        assertTrue(instanceService.findAll().isEmpty());

        jdbcTemplate.update("INSERT INTO MC_CORE (ID, CORE_NAME, CORE_TYPE, CORE_GAME_VERSION, CORE_PATH, CREATE_TIME, UPDATE_TIME) VALUES (1, 'Paper', 'PAPER', '1.21.1', 'core/paper.jar', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)");
        jdbcTemplate.update("INSERT INTO MC_JAVA (ID, JAVA_NAME, JAVA_VERSION, JAVA_PATH, CREATE_TIME, UPDATE_TIME) VALUES (2, 'Java', '21', 'java', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)");
        jdbcTemplate.update("INSERT INTO MC_INSTANCE (ID, INSTANCE_CORE_ID, INSTANCE_JAVA_ID, INSTANCE_NAME, INSTANCE_MIN_MEMORY_MB, INSTANCE_MAX_MEMORY_MB, INSTANCE_PORT, CREATE_TIME, UPDATE_TIME) VALUES (3, 1, 2, '测试实例', 1024, 2048, 25565, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)");
        jdbcTemplate.update("INSERT INTO MC_INSTANCE (ID, INSTANCE_CORE_ID, INSTANCE_JAVA_ID, INSTANCE_NAME, INSTANCE_MIN_MEMORY_MB, INSTANCE_MAX_MEMORY_MB, INSTANCE_PORT, CREATE_TIME, UPDATE_TIME) VALUES (4, 1, 2, '第二个实例', 1024, 2048, 25566, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)");
        sqlSessionTemplate.clearCache();

        InstanceVO detail = instanceService.findById(3L);
        assertEquals("测试实例", detail.instanceName());
        assertEquals("Paper", detail.core().coreName());
        assertEquals("21", detail.java().javaVersion());
        assertEquals("PAPER", detail.core().coreType());
        assertEquals("STOPPED", detail.instanceStatus());
        assertEquals("EASY", detail.instanceGameDifficulty());
        assertEquals("SURVIVAL", detail.instanceGameMode());
        assertEquals("DISABLED", detail.instanceWhitelistMode());
        assertEquals("ENABLED", detail.instanceOnlineMode());
        assertEquals(List.of(), detail.instanceJvmArguments());

        instanceMapper.update(null, Wrappers.<InstanceEntity>lambdaUpdate()
            .eq(InstanceEntity::getId, 3L)
            .set(InstanceEntity::getInstanceStatus, InstanceStatus.STARTED));
        assertEquals("STARTED", jdbcTemplate.queryForObject("SELECT INSTANCE_STATUS FROM MC_INSTANCE WHERE ID = 3", String.class));
        assertEquals("STARTED", instanceService.findById(3L).instanceStatus());

        List<InstanceVO> instances = instanceService.findAll();
        assertEquals(2, instances.size());
        assertTrue(instances.stream().allMatch(item -> item.core().id().equals("1") && item.java().id().equals("2")));
        assertThrows(BusinessException.class, () -> instanceService.findById(99L));

        jdbcTemplate.update("UPDATE MC_INSTANCE SET INSTANCE_CORE_ID = 99 WHERE ID = 4");
        sqlSessionTemplate.clearCache();
        assertThrows(BusinessException.class, () -> instanceService.findAll());
    }

    /**
     * 验证业务编码与服务端配置值的转换
     *
     * @param directory 临时目录
     */
    @Test
    void writeConfiguration(@TempDir Path directory) throws Exception {
        assertEquals(InstanceGameDifficulty.NORMAL, InstanceGameDifficulty.findByCode("NORMAL"));
        assertEquals(InstanceGameDifficulty.NORMAL, InstanceGameDifficulty.findByValue("normal"));
        assertEquals(InstanceGameMode.CREATIVE, InstanceGameMode.findByCode("CREATIVE"));
        assertEquals(InstanceGameMode.CREATIVE, InstanceGameMode.findByValue("creative"));
        assertThrows(BusinessException.class, () -> CoreType.findByCode("paper"));
        assertThrows(BusinessException.class, () -> EnableStatus.findByCode("1"));
        assertThrows(BusinessException.class, () -> InstanceGameDifficulty.findByCode("normal"));

        InstanceEntity instance = InstanceEntity.builder()
            .instanceWorkingDirectory("instance")
            .instanceAddress("127.0.0.1")
            .instancePort(25565)
            .instanceMaxPlayers(20)
            .instanceGameDifficulty(InstanceGameDifficulty.NORMAL)
            .instanceGameMode(InstanceGameMode.CREATIVE)
            .instanceWhitelistMode(EnableStatus.ENABLED)
            .instanceOnlineMode(EnableStatus.DISABLED)
            .build();
        new InstanceConfigService(new MinehubProperties(directory)).createServerProperties(instance);
        String content = Files.readString(directory.resolve("instance/server.properties"));
        assertTrue(content.contains("difficulty=normal"));
        assertTrue(content.contains("gamemode=creative"));
        assertTrue(content.contains("white-list=true"));
        assertTrue(content.contains("online-mode=false"));
    }
}
