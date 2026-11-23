package com.minehub.minecraftmanager.admin.core.infrastructure.persistence.repository;

import com.minehub.minecraftmanager.admin.core.domain.enums.CoreType;
import com.minehub.minecraftmanager.admin.core.domain.model.CoreInfo;
import com.minehub.minecraftmanager.admin.core.domain.repository.CoreRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 验证核心信息更新时刷新更新时间
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@SpringBootTest
class CoreRepositoryImplTest {

    @Autowired
    private CoreRepository repository;

    /** 更新核心信息后重新读取最新更新时间 */
    @Test
    @Transactional
    void refreshesUpdateTime() {
        CoreInfo created = repository.insert(new CoreInfo(
                null, "timestamp-test", CoreType.PURPUR, "1.21.1", "core/timestamp-test.jar", null, null, null
        ));
        Instant originalUpdateTime = created.updateTime();
        CoreInfo changed = new CoreInfo(created.id(), "timestamp-test-updated", created.coreType(), created.gameVersion(),
                created.filePath(), created.description(), created.createTime(), originalUpdateTime);

        assertTrue(repository.update(changed));
        CoreInfo updated = repository.findById(created.id()).orElseThrow();
        assertTrue(updated.updateTime().isAfter(originalUpdateTime));
    }
}
