package com.minehub.minecraftmanager.admin.common.interfaces.utils;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * 验证接口 ID 转换行为
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

class IdConverterTest {

    /** 验证接口转换保留大数值 ID */
    @Test
    void preservesLargeIdsAcrossTheApiBoundary() {
        Long id = 2119710618482040834L;
        assertEquals("2119710618482040834", IdConverter.toString(id));
        assertEquals(id, IdConverter.toLong("2119710618482040834"));
    }

    /** 验证空值保留和无效 ID 拒绝 */
    @Test
    void preservesNullAndRejectsInvalidIds() {
        assertNull(IdConverter.toString(null));
        assertNull(IdConverter.toLong(null));
        assertThrows(NumberFormatException.class, () -> IdConverter.toLong("invalid"));
        assertThrows(NumberFormatException.class, () -> IdConverter.toLong("9223372036854775808"));
    }
}
