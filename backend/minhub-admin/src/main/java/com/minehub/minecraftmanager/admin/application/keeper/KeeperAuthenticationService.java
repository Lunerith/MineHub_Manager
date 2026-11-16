package com.minehub.minecraftmanager.admin.application.keeper;

import com.minehub.minecraftmanager.admin.domain.keeper.model.Keeper;
import com.minehub.minecraftmanager.admin.domain.keeper.repository.KeeperRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 验证 Keeper 的连接凭证
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Service
@RequiredArgsConstructor
public class KeeperAuthenticationService {

    private static final Pattern KEY_PATTERN = Pattern.compile("mhk_([A-Za-z0-9_-]{22})\\.([A-Za-z0-9_-]{43})");

    private final KeeperRepository repository;

    /**
     * 验证连接密钥并返回 Keeper 和凭证标识
     *
     * @param key 完整连接密钥
     */
    @Transactional(readOnly = true)
    public Optional<AuthenticatedKeeper> authenticate(String key) {
        if (key == null) return Optional.empty();
        Matcher matcher = KEY_PATTERN.matcher(key);
        if (!matcher.matches()) return Optional.empty();

        Optional<Keeper> keeper = repository.findByCredentialId(matcher.group(1));
        if (keeper.isEmpty() || keeper.get().getCredential() == null) return Optional.empty();
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256")
                .digest(matcher.group(2).getBytes(StandardCharsets.UTF_8));
            if (!MessageDigest.isEqual(hash, keeper.get().getCredential().hash())) return Optional.empty();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 不可用", e);
        }
        return Optional.of(new AuthenticatedKeeper(keeper.get().getId(), matcher.group(1)));
    }

    /**
     * 已认证的 Keeper 连接身份
     *
     * @param keeperId     Keeper 标识
     * @param credentialId 凭证标识
     */
    public record AuthenticatedKeeper(Long keeperId, String credentialId) {
    }
}
