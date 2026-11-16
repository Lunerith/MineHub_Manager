package com.minehub.minecraftmanager.admin.interfaces.keeper;

import com.jayway.jsonpath.JsonPath;
import com.minehub.minecraftmanager.admin.infrastructure.keeper.mapper.KeeperMapper;
import com.minehub.minecraftmanager.admin.infrastructure.keeper.entity.KeeperRow;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.http.HttpHeaders;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import org.slf4j.LoggerFactory;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * 验证 Keeper 接口和凭证持久化
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_CLASS)
class KeeperControllerTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private KeeperMapper mapper;

    /** 验证方法不支持时保留允许的方法和业务码 */
    @Test
    void preservesAllowHeader() throws Exception {
        MockMvc mvc = MockMvcBuilders.webAppContextSetup(context).build();
        mvc.perform(put("/api/keepers"))
            .andExpect(status().isMethodNotAllowed())
            .andExpect(header().string(HttpHeaders.ALLOW, org.hamcrest.Matchers.allOf(
                org.hamcrest.Matchers.containsString("GET"), org.hamcrest.Matchers.containsString("POST"))))
            .andExpect(jsonPath("$.code").value(400));
    }

    /** 验证签发, 列表, 轮换和吊销流程 */
    @Test
    void managesKeeperCredentials() throws Exception {
        Logger mapperLogger = (Logger) LoggerFactory.getLogger(KeeperMapper.class);
        assertTrue(mapperLogger.getEffectiveLevel().isGreaterOrEqual(Level.INFO));
        MockMvc mvc = MockMvcBuilders.webAppContextSetup(context).build();
        String created = mvc.perform(post("/api/keepers").contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"测试节点\"}"))
            .andExpect(status().isCreated())
            .andExpect(header().string("Cache-Control", "no-store"))
            .andReturn().getResponse().getContentAsString();
        String id = JsonPath.read(created, "$.data.keeperId");
        String firstKey = JsonPath.read(created, "$.data.key");
        KeeperRow row = mapper.selectById(Long.valueOf(id));
        String[] parts = firstKey.split("\\.", 2);
        assertEquals(parts[0].substring(4), row.getCredentialId());
        assertArrayEquals(MessageDigest.getInstance("SHA-256").digest(parts[1].getBytes(StandardCharsets.UTF_8)),
            row.getCredentialHash());

        String list = mvc.perform(get("/api/keepers"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data[0].keyStatus").value("ACTIVE"))
            .andReturn().getResponse().getContentAsString();
        assertFalse(list.contains(firstKey));
        assertFalse(list.contains("credential"));

        String rotated = mvc.perform(post("/api/keepers/{id}/key", id))
            .andExpect(status().isOk())
            .andExpect(header().string("Cache-Control", "no-store"))
            .andReturn().getResponse().getContentAsString();
        assertNotEquals(firstKey, JsonPath.read(rotated, "$.data.key"));
        assertNotEquals(row.getCredentialId(), mapper.selectById(Long.valueOf(id)).getCredentialId());

        mvc.perform(delete("/api/keepers/{id}/key", id)).andExpect(status().isOk());
        KeeperRow revoked = mapper.selectById(Long.valueOf(id));
        assertNull(revoked.getCredentialId());
        assertNull(revoked.getCredentialHash());
        mvc.perform(delete("/api/keepers/{id}/key", id)).andExpect(status().isOk());
        mvc.perform(get("/api/keepers")).andExpect(jsonPath("$.data[0].keyStatus").value("REVOKED"));
        mvc.perform(post("/api/keepers/999/key")).andExpect(status().isNotFound());
        mvc.perform(post("/api/keepers").contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"  \"}"))
            .andExpect(status().isBadRequest());
    }
}
