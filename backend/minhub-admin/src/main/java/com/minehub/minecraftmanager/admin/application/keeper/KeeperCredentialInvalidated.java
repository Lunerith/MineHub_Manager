package com.minehub.minecraftmanager.admin.application.keeper;

/**
 * 已替换或吊销的 Keeper 凭证
 *
 * @param keeperId     Keeper 标识
 * @param credentialId 已失效的凭证标识
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

public record KeeperCredentialInvalidated(Long keeperId, String credentialId) {
}
