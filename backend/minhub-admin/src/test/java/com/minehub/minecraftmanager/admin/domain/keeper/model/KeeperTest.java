package com.minehub.minecraftmanager.admin.domain.keeper.model;

import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 验证 Keeper 凭证状态及摘要隔离
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

class KeeperTest {

    /** 验证凭证摘要不会被外部修改 */
    @Test
    void protectsCredentialHash() {
        byte[] hash = new byte[32];
        KeeperCredential credential = new KeeperCredential("credential", hash);
        hash[0] = 1;
        byte[] returned = credential.getHash();
        returned[1] = 1;

        assertArrayEquals(new byte[32], credential.getHash());
        assertThrows(IllegalArgumentException.class, () -> new KeeperCredential("credential", new byte[31]));
    }

    /** 验证替换和重复吊销凭证的状态变化 */
    @Test
    void replacesAndRevokesCredential() {
        Instant created = Instant.parse("2026-01-01T00:00:00Z");
        Instant changed = created.plusSeconds(1);
        Keeper keeper = new Keeper(1L, "Keeper", null, created, created);
        KeeperCredential credential = new KeeperCredential("credential", new byte[32]);

        keeper.replaceCredential(credential, changed);
        assertSame(credential, keeper.getCredential());
        assertEquals(changed, keeper.getUpdateTime());
        assertThrows(NullPointerException.class, () -> keeper.replaceCredential(credential, null));
        assertSame(credential, keeper.getCredential());

        Instant revoked = changed.plusSeconds(1);
        keeper.revokeCredential(revoked);
        keeper.revokeCredential(revoked.plusSeconds(1));
        assertNull(keeper.getCredential());
        assertEquals(revoked, keeper.getUpdateTime());
    }
}
