package com.minehub.minecraftmanager.admin.domain.keeper.model;

import java.util.Objects;

/**
 * Keeper 当前连接凭证的标识和密钥摘要
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

public record KeeperCredential(String id, byte[] hash) {

    /**
     * 创建凭证状态
     *
     * @param id   凭证标识
     * @param hash 密钥的 SHA-256 摘要
     */
    public KeeperCredential(String id, byte[] hash) {
        if (id == null || id.isBlank() || id.length() > 64) {
            throw new IllegalArgumentException("凭证标识不能为空且长度不能超过 64");
        }
        Objects.requireNonNull(hash, "凭证摘要不能为空");
        if (hash.length != 32) {
            throw new IllegalArgumentException("凭证摘要长度必须为 32 字节");
        }
        this.id = id;
        this.hash = hash.clone();
    }

    /**
     * 获取凭证标识
     */
    @Override
    public String id() {
        return id;
    }

    /**
     * 获取凭证摘要的副本
     */
    @Override
    public byte[] hash() {
        return hash.clone();
    }
}
