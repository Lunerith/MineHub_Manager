package com.minehub.minecraftmanager.admin;

import org.json.JSONArray;
import org.json.JSONException;
import org.junit.jupiter.api.Test;
import org.skyscreamer.jsonassert.JSONAssert;

import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * 验证 JSON 依赖的解析行为
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

class JsonDependencyTest {

    /** 验证 JSON 断言依赖正常工作 */
    @Test
    void jsonAssertWorksWithReplacement() throws JSONException {
        JSONAssert.assertEquals("{\"name\":\"MineHub\"}", "{\"name\":\"MineHub\"}", true);
    }

    /** 验证过深嵌套的 JSON 被拒绝 */
    @Test
    void deeplyNestedJsonIsRejected() {
        String json = "[".repeat(10000) + "]".repeat(10000);
        assertThrows(JSONException.class, () -> new JSONArray(json));
    }
}
