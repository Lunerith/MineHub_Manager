package com.minehub.minecraftmanager.admin.instance.application.service;

import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.minehub.minecraftmanager.admin.common.domain.enums.EnableStatus;
import com.minehub.minecraftmanager.admin.common.domain.enums.ResultCode;
import com.minehub.minecraftmanager.admin.common.domain.exception.BusinessException;
import com.minehub.minecraftmanager.admin.common.infrastructure.constants.MineHubPathConstants;
import com.minehub.minecraftmanager.admin.common.infrastructure.properties.MinehubProperties;
import com.minehub.minecraftmanager.admin.instance.domain.enums.InstanceGameDifficulty;
import com.minehub.minecraftmanager.admin.instance.domain.enums.InstanceGameMode;
import com.minehub.minecraftmanager.admin.instance.infrastructure.persistence.entity.InstanceEntity;
import com.minehub.minecraftmanager.admin.instance.infrastructure.persistence.mapper.InstanceMapper;
import com.minehub.minecraftmanager.admin.instance.interfaces.vo.InstancePropertiesVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.*;

/**
 * 生成实例配置文件
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Slf4j
@Service
@RequiredArgsConstructor
public class InstanceConfigService extends ServiceImpl<InstanceMapper, InstanceEntity> {

    private final MinehubProperties properties; // 项目配置

    /**
     * 创建 EULA 文件
     *
     * @param instance 实例信息
     */
    public void createEula(InstanceEntity instance) throws IOException {
        Path directory = properties.dataRoot().resolve(instance.getInstanceWorkingDirectory());
        Files.createDirectories(directory);
        Files.writeString(directory.resolve("eula.txt"), "eula=true\n", StandardOpenOption.CREATE_NEW);
    }

    /**
     * 创建服务端配置文件
     *
     * @param instance 实例信息
     */
    public void createServerProperties(InstanceEntity instance) throws IOException {
        Path directory = properties.dataRoot().resolve(instance.getInstanceWorkingDirectory());
        Files.createDirectories(directory);
        String content = """
            server-ip=%s
            server-port=%d
            max-players=%d
            difficulty=%s
            gamemode=%s
            white-list=%s
            online-mode=%s
            """.formatted(
            instance.getInstanceAddress(),
            instance.getInstancePort(),
            instance.getInstanceMaxPlayers(),
            instance.getInstanceGameDifficulty().getValue(),
            instance.getInstanceGameMode().getValue(),
            instance.getInstanceWhitelistMode() == EnableStatus.ENABLED,
            instance.getInstanceOnlineMode() == EnableStatus.ENABLED
        );
        Files.writeString(directory.resolve("server.properties"), content, StandardOpenOption.CREATE_NEW);
    }

    /**
     * 读取服务端配置文件
     *
     * @param id    实例 ID
     * @return      配置项列表
     */
    public List<InstancePropertiesVO> readServerProperties(Long id) throws IOException {
        // 读取配置文件内容
        Path path = properties.dataRoot().resolve(MineHubPathConstants.INSTANCE_DIRECTORY).resolve(id.toString()).resolve("server.properties");
        if (Files.notExists(path)) throw new BusinessException(ResultCode.NOT_FOUND, "读取配置文件失败, 该文件不存在");
        Properties config = new Properties();
        try (var reader = Files.newBufferedReader(path)) { config.load(reader); }

        // 循环遍历配置项, 处理特殊项的控件类型
        return config.stringPropertyNames().stream()
            .sorted()
            .map(key -> {
                String value = config.getProperty(key);
                return switch (key) {
                    case "difficulty" -> new InstancePropertiesVO(
                        key,
                        value,
                        "select",
                        Arrays.stream(InstanceGameDifficulty.values())
                            .map(item -> new InstancePropertiesVO.Option(item.getValue(), item.getDescription()))
                            .toList()
                    );
                    case "gamemode" -> new InstancePropertiesVO(
                        key,
                        value,
                        "select",
                        Arrays.stream(InstanceGameMode.values())
                            .map(item -> new InstancePropertiesVO.Option(item.getValue(), item.getDescription()))
                            .toList()
                    );
                    default -> new InstancePropertiesVO(
                        key,
                        value,
                        "true".equals(value) || "false".equals(value) ? "boolean" : "input",
                        List.of()
                    );
                };
            }).toList();
    }

    /**
     * 更新服务端配置文件
     *
     * @param id        实例 ID
     * @param updates   需要更新的配置项
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateServerProperties(Long id, Map<String, String> updates) throws IOException {
        // 读取配置文件
        Path path = properties.dataRoot().resolve(MineHubPathConstants.INSTANCE_DIRECTORY).resolve(id.toString()).resolve("server.properties");
        if (Files.notExists(path)) throw new BusinessException(ResultCode.NOT_FOUND, "更新配置文件失败, 该文件不存在");
        Properties config = new Properties();
        try (var reader = Files.newBufferedReader(path)) { config.load(reader); }

        // 将实例表中存在的配置项转换为实体字段
        InstanceEntity instance = new InstanceEntity();
        instance.setId(id);
        boolean hasInstanceChanges = false;

        for (Map.Entry<String, String> entry : updates.entrySet()) {
            String key = entry.getKey();
            String value = entry.getValue();
            boolean changed = switch (key) {
                case "server-ip" -> { instance.setInstanceAddress(value); yield true; }
                case "server-port" -> { instance.setInstancePort(Integer.valueOf(value)); yield true; }
                case "max-players" -> { instance.setInstanceMaxPlayers(Integer.valueOf(value)); yield true; }
                case "difficulty" -> { instance.setInstanceGameDifficulty(InstanceGameDifficulty.findByValue(value)); yield true; }
                case "gamemode" -> { instance.setInstanceGameMode(InstanceGameMode.findByValue(value)); yield true; }
                case "white-list", "online-mode" -> {
                    if (!"true".equals(value) && !"false".equals(value)) throw new BusinessException(ResultCode.BAD_REQUEST, "配置项的布尔值无效: " + key);
                    EnableStatus status = "true".equals(value) ? EnableStatus.ENABLED : EnableStatus.DISABLED;
                    if ("white-list".equals(key)) instance.setInstanceWhitelistMode(status);
                    else instance.setInstanceOnlineMode(status);
                    yield true;
                }
                default -> false;
            };
            if (changed) hasInstanceChanges = true;
        }

        // 存在实例表字段时同步数据库
        if (hasInstanceChanges && !updateById(instance)) throw new BusinessException(ResultCode.NOT_FOUND, "当前实例不存在或更新失败");

        // 按实例 ID 创建备份目录并备份原配置
        Path backupDirectory = properties.dataRoot().resolve(MineHubPathConstants.BACKUP_DIRECTORY).resolve(id.toString());
        Files.createDirectories(backupDirectory);
        Path backup = backupDirectory.resolve("server.properties." + UUID.randomUUID() + ".bak");
        Files.copy(path, backup);

        // 写入配置文件, 失败时尝试恢复备份
        try {
            updates.forEach(config::setProperty);
            try (var writer = Files.newBufferedWriter(path)) { config.store(writer, null); }
        } catch (IOException | RuntimeException exception) {
            try { Files.copy(backup, path, StandardCopyOption.REPLACE_EXISTING); }
            catch (IOException restoreException) { exception.addSuppressed(restoreException); }
            throw exception;
        }

        // 文件写入成功后, 注册事务回滚时的恢复操作
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCompletion(int status) {
                if (status != STATUS_ROLLED_BACK) return;
                try { Files.copy(backup, path, StandardCopyOption.REPLACE_EXISTING); }
                catch (IOException exception) { log.error("数据库已回滚, 但配置文件恢复失败: {}", backup, exception); }
            }
        });

    }
}
