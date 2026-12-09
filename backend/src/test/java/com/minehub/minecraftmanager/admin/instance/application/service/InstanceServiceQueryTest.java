package com.minehub.minecraftmanager.admin.instance.application.service;

import com.minehub.minecraftmanager.admin.common.domain.exception.BusinessException;
import com.minehub.minecraftmanager.admin.instance.interfaces.vo.InstanceVO;
import org.mybatis.spring.SqlSessionTemplate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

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

    /** 验证实例列表和关联数据查询 */
    @Test
    void findDetails() {
        assertTrue(instanceService.findAll().isEmpty());

        jdbcTemplate.update("INSERT INTO MC_CORE (ID, CORE_NAME, CORE_TYPE, CORE_GAME_VERSION, CORE_PATH, CREATE_TIME, UPDATE_TIME) VALUES (1, 'Paper', 1, '1.21.1', 'core/paper.jar', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)");
        jdbcTemplate.update("INSERT INTO MC_JAVA (ID, JAVA_NAME, JAVA_VERSION, JAVA_PATH, CREATE_TIME, UPDATE_TIME) VALUES (2, 'Java', '21', 'java', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)");
        jdbcTemplate.update("INSERT INTO MC_INSTANCE (ID, INSTANCE_CORE_ID, INSTANCE_JAVA_ID, INSTANCE_NAME, INSTANCE_MIN_MEMORY_MB, INSTANCE_MAX_MEMORY_MB, INSTANCE_PORT, CREATE_TIME, UPDATE_TIME) VALUES (3, 1, 2, '测试实例', 1024, 2048, 25565, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)");
        jdbcTemplate.update("INSERT INTO MC_INSTANCE (ID, INSTANCE_CORE_ID, INSTANCE_JAVA_ID, INSTANCE_NAME, INSTANCE_MIN_MEMORY_MB, INSTANCE_MAX_MEMORY_MB, INSTANCE_PORT, CREATE_TIME, UPDATE_TIME) VALUES (4, 1, 2, '第二个实例', 1024, 2048, 25566, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)");
        sqlSessionTemplate.clearCache();

        InstanceVO detail = instanceService.findById(3L);
        assertEquals("测试实例", detail.instanceName());
        assertEquals("Paper", detail.core().coreName());
        assertEquals("21", detail.java().javaVersion());
        assertEquals(List.of(), detail.instanceJvmArguments());

        List<InstanceVO> instances = instanceService.findAll();
        assertEquals(2, instances.size());
        assertTrue(instances.stream().allMatch(item -> item.core().id().equals("1") && item.java().id().equals("2")));
        assertThrows(BusinessException.class, () -> instanceService.findById(99L));

        jdbcTemplate.update("UPDATE MC_INSTANCE SET INSTANCE_CORE_ID = 99 WHERE ID = 4");
        sqlSessionTemplate.clearCache();
        assertThrows(BusinessException.class, () -> instanceService.findAll());
    }
}
