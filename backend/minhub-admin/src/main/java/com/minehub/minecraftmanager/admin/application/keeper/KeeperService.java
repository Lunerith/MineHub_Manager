package com.minehub.minecraftmanager.admin.application.keeper;

import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.minehub.minecraftmanager.admin.domain.keeper.model.Keeper;
import com.minehub.minecraftmanager.admin.domain.keeper.model.KeeperCredential;
import com.minehub.minecraftmanager.admin.domain.keeper.repository.KeeperRepository;
import com.minehub.minecraftmanager.admin.infrastructure.keeper.exception.KeeperNotFoundException;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.stereotype.Service;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.transaction.annotation.Transactional;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.List;

/**
 * 管理 Keeper 及其连接凭证
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Service
@RequiredArgsConstructor
public class KeeperService {

    private final KeeperRepository repository;
    private final ApplicationEventPublisher eventPublisher;
    private final SecureRandom random = new SecureRandom();

    /**
     * 创建 Keeper 并签发连接密钥
     *
     * @param name Keeper 名称
     */
    @Transactional
    public IssuedKey create(String name) {
        Instant now = Instant.now();
        String credentialId = randomValue(16);
        String secret = randomValue(32);
        Keeper keeper = new Keeper(IdWorker.getId(), name, new KeeperCredential(credentialId, hash(secret)), now, now);
        repository.insert(keeper);
        return new IssuedKey(keeper, "mhk_" + credentialId + "." + secret);
    }

    /** 查询 Keeper 列表 */
    @Transactional(readOnly = true)
    public List<Keeper> list() {
        return repository.findAll();
    }

    /**
     * 轮换 Keeper 连接密钥
     *
     * @param id Keeper 标识
     */
    @Transactional
    public IssuedKey rotate(Long id) {
        Keeper keeper = repository.findByIdForUpdate(id).orElseThrow(KeeperNotFoundException::new);
        KeeperCredential previous = keeper.getCredential();
        String credentialId = randomValue(16);
        String secret = randomValue(32);
        keeper.replaceCredential(new KeeperCredential(credentialId, hash(secret)), Instant.now());
        repository.update(keeper);
        if (previous != null) eventPublisher.publishEvent(new KeeperCredentialInvalidated(id, previous.id()));
        return new IssuedKey(keeper, "mhk_" + credentialId + "." + secret);
    }

    /**
     * 吊销 Keeper 连接密钥
     *
     * @param id Keeper 标识
     */
    @Transactional
    public void revoke(Long id) {
        Keeper keeper = repository.findByIdForUpdate(id).orElseThrow(KeeperNotFoundException::new);
        if (keeper.getCredential() != null) {
            String credentialId = keeper.getCredential().id();
            keeper.revokeCredential(Instant.now());
            repository.update(keeper);
            eventPublisher.publishEvent(new KeeperCredentialInvalidated(id, credentialId));
        }
    }

    /**
     * 生成 URL 安全的随机值
     *
     * @param length 随机字节数
     */
    private String randomValue(int length) {
        byte[] bytes = new byte[length];
        random.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    /**
     * 计算密钥的 SHA-256 摘要
     *
     * @param secret 随机密钥
     */
    private byte[] hash(String secret) {
        try {
            return MessageDigest.getInstance("SHA-256").digest(secret.getBytes(StandardCharsets.UTF_8));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 不可用", e);
        }
    }

    /**
     * 一次性签发结果
     *
     * @param keeper 已保存的 Keeper
     * @param key    仅在签发时返回的密钥
     */
    public record IssuedKey(Keeper keeper, String key) {
        @Override
        public @NonNull String toString() {
            return "IssuedKey[keeperId=" + keeper.getId() + "]";
        }
    }
}
