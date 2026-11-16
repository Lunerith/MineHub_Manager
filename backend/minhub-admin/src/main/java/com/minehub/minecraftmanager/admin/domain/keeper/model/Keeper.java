package com.minehub.minecraftmanager.admin.domain.keeper.model;

import lombok.Getter;

import java.time.Instant;
import java.util.Objects;

/**
 * 管理 Keeper 身份及其当前连接凭证
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Getter
public class Keeper {

    private final Long id;

    private final String name;

    private KeeperCredential credential;

    private final Instant createTime;

    private Instant updateTime;

    /**
     * 创建或恢复 Keeper 状态
     *
     * @param id         Keeper 标识
     * @param name       Keeper 名称
     * @param credential 当前凭证, 为 null 表示没有有效凭证
     * @param createTime 创建时间
     * @param updateTime 最后更新时间
     */
    public Keeper(Long id, String name, KeeperCredential credential, Instant createTime, Instant updateTime) {
        this.id = Objects.requireNonNull(id, "Keeper 标识不能为空");
        if (name == null || name.isBlank() || name.length() > 100) {
            throw new IllegalArgumentException("Keeper 名称不能为空且长度不能超过 100");
        }
        this.name = name;
        this.credential = credential;
        this.createTime = Objects.requireNonNull(createTime, "创建时间不能为空");
        this.updateTime = Objects.requireNonNull(updateTime, "更新时间不能为空");
    }

    /**
     * 替换当前连接凭证
     *
     * @param credential 新的连接凭证
     * @param updateTime 凭证变更时间
     */
    public void replaceCredential(KeeperCredential credential, Instant updateTime) {
        KeeperCredential newCredential = Objects.requireNonNull(credential, "凭证不能为空");
        Instant changedAt = Objects.requireNonNull(updateTime, "更新时间不能为空");
        this.credential = newCredential;
        this.updateTime = changedAt;
    }

    /**
     * 吊销当前连接凭证
     *
     * @param updateTime 凭证变更时间
     */
    public void revokeCredential(Instant updateTime) {
        Instant changedAt = Objects.requireNonNull(updateTime, "更新时间不能为空");
        if (credential != null) {
            credential = null;
            this.updateTime = changedAt;
        }
    }
}
