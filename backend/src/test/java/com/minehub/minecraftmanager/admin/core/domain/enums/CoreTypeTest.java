package com.minehub.minecraftmanager.admin.core.domain.enums;

import com.minehub.minecraftmanager.admin.common.domain.exception.BusinessException;
import com.minehub.minecraftmanager.admin.common.infrastructure.results.ResultCode;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * 验证核心类型编码转换
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

class CoreTypeTest {

    /** 支持转换有效的核心类型编码 */
    @Test
    void convertsValidCodes() {
        assertEquals(CoreType.PAPER, CoreType.findCode(0));
        assertEquals(CoreType.PURPUR, CoreType.findCode(1));
    }

    /** 拒绝空编码和未定义的编码 */
    @Test
    void rejectsInvalidCodes() {
        BusinessException missing = assertThrows(BusinessException.class, () -> CoreType.findCode(null));
        BusinessException unknown = assertThrows(BusinessException.class, () -> CoreType.findCode(2));

        assertEquals(ResultCode.BAD_REQUEST, missing.getResultCode());
        assertEquals("核心类型无效", missing.getMessage());
        assertEquals(ResultCode.BAD_REQUEST, unknown.getResultCode());
        assertEquals("核心类型无效", unknown.getMessage());
    }
}
