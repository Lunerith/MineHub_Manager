package com.minehub.minecraftmanager.admin.core.application.assembler;

import com.minehub.minecraftmanager.admin.core.domain.enums.CoreType;
import com.minehub.minecraftmanager.admin.core.domain.model.CoreInfo;
import com.minehub.minecraftmanager.admin.core.interfaces.dto.CoreSaveDTO;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * 验证核心请求转换
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

class CoreAssemblerTest {

    private final CoreAssembler assembler = new CoreAssembler();

    /** 创建时组装请求和文件信息 */
    @Test
    void createsCoreFromRequest() {
        CoreSaveDTO dto = new CoreSaveDTO();
        dto.setName(" test ");
        dto.setGameVersion(" 1.21 ");
        dto.setDescription("  ");

        CoreInfo core = assembler.toDomain(dto, null, "core/test.jar", CoreType.PAPER);

        assertNull(core.id());
        assertEquals("test", core.name());
        assertEquals("1.21", core.gameVersion());
        assertEquals("core/test.jar", core.filePath());
        assertNull(core.description());
        assertNull(core.createTime());
        assertNull(core.updateTime());
    }

    /** 更新时保留原有标识和时间 */
    @Test
    void preservesExistingIdentityAndTimes() {
        Instant created = Instant.parse("2026-01-01T00:00:00Z");
        Instant updated = Instant.parse("2026-01-02T00:00:00Z");
        CoreInfo existing = new CoreInfo(1L, "old", CoreType.PAPER, "1.20", "core/old.jar", null, created, updated);
        CoreSaveDTO dto = new CoreSaveDTO();
        dto.setName(" new ");
        dto.setGameVersion(" 1.21 ");
        dto.setDescription(" description ");

        CoreInfo core = assembler.toDomain(dto, existing, "core/new.jar", CoreType.PURPUR);

        assertEquals(1L, core.id());
        assertEquals(created, core.createTime());
        assertEquals(updated, core.updateTime());
        assertEquals("new", core.name());
        assertEquals(CoreType.PURPUR, core.coreType());
        assertEquals("1.21", core.gameVersion());
        assertEquals("core/new.jar", core.filePath());
        assertEquals("description", core.description());
    }
}
