package com.minehub.minecraftmanager.testing.audit;

import com.minehub.minecraftmanager.admin.AdminApplication;
import org.junit.jupiter.api.Test;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 验证持久化对象的审计字段
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@SpringBootTest(classes = {AdminApplication.class, AuditPersistenceTest.MapperConfiguration.class}, webEnvironment = SpringBootTest.WebEnvironment.NONE)
class AuditPersistenceTest {

    @Configuration(proxyBeanMethods = false)
    @MapperScan(basePackageClasses = AuditTestMapper.class)
    static class MapperConfiguration {
    }

    @Autowired
    private AuditTestMapper mapper;

    @Autowired
    private JdbcTemplate jdbc;

    /** 验证新增和更新时的主键及审计时间 */
    @Test
    void assignsIdAndPersistsAuditTimesOnInsertAndUpdate() {
        jdbc.execute("CREATE TABLE audit_check (id BIGINT PRIMARY KEY, name VARCHAR(100), created_at TIMESTAMP(6) WITH TIME ZONE, updated_at TIMESTAMP(6) WITH TIME ZONE)");
        AuditTestEntity entity = new AuditTestEntity();
        entity.setName("initial");
        mapper.insert(entity);

        assertNotNull(entity.getId());
        assertTrue(entity.getId() > 0);
        assertNotNull(entity.getCreatedAt());
        assertEquals(entity.getCreatedAt(), entity.getUpdatedAt());
        AuditTestEntity stored = mapper.selectById(entity.getId());
        assertEquals(entity.getCreatedAt().truncatedTo(ChronoUnit.MICROS), stored.getCreatedAt());
        assertEquals(stored.getCreatedAt(), stored.getUpdatedAt());

        Instant oldUpdate = Instant.parse("2000-01-01T00:00:00Z");
        Instant originalCreatedAt = stored.getCreatedAt();
        stored.setCreatedAt(oldUpdate);
        stored.setUpdatedAt(oldUpdate);
        stored.setName("updated");
        mapper.updateById(stored);
        AuditTestEntity updated = mapper.selectById(entity.getId());
        assertEquals(originalCreatedAt, updated.getCreatedAt());
        assertTrue(updated.getUpdatedAt().isAfter(oldUpdate));
        assertEquals("updated", updated.getName());
    }
}
