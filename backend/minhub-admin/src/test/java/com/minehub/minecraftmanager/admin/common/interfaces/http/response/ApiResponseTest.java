package com.minehub.minecraftmanager.admin.common.interfaces.http.response;

import com.minehub.minecraftmanager.admin.AdminApplication;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import tools.jackson.databind.ObjectMapper;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 验证接口响应结构和 JSON 输出
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@SpringBootTest(classes = AdminApplication.class, webEnvironment = SpringBootTest.WebEnvironment.NONE)
class ApiResponseTest {

    @Autowired
    private ObjectMapper objectMapper;

    /** 验证成功响应保留数据和字符串 ID */
    @Test
    void serializesSuccessResponse() throws Exception {
        long before = System.currentTimeMillis();
        ApiResponse<Map<String, String>> response = ApiResponse.success(Map.of("id", "2119710618482040834"));
        long after = System.currentTimeMillis();
        assertTrue(response.getTimestamp() >= before && response.getTimestamp() <= after);
        assertEquals("{\"code\":0,\"message\":\"操作成功\",\"data\":{\"id\":\"2119710618482040834\"},\"timestamp\":" + response.getTimestamp() + "}", objectMapper.writeValueAsString(response));
    }

    /** 验证无数据成功响应和错误响应 */
    @Test
    void serializesResponsesWithoutData() throws Exception {
        ApiResponse<Void> success = ApiResponse.success();
        ApiResponse<Void> error = ApiResponse.error(ResponseCode.BAD_REQUEST);
        assertEquals("{\"code\":0,\"message\":\"操作成功\",\"timestamp\":" + success.getTimestamp() + "}", objectMapper.writeValueAsString(success));
        assertEquals("{\"code\":400,\"message\":\"请求参数错误\",\"timestamp\":" + error.getTimestamp() + "}", objectMapper.writeValueAsString(error));
    }

    /** 验证错误响应拒绝无效的响应码 */
    @Test
    void rejectsInvalidErrorCodes() {
        assertThrows(IllegalArgumentException.class, () -> ApiResponse.error(ResponseCode.SUCCESS));
        assertThrows(IllegalArgumentException.class, () -> ApiResponse.error(null));
        assertEquals(ResponseCode.NOT_FOUND.getCode(), ApiResponse.error(ResponseCode.NOT_FOUND).getCode());
    }
}
