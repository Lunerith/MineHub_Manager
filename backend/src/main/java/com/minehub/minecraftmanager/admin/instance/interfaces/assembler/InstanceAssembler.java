package com.minehub.minecraftmanager.admin.instance.interfaces.assembler;

import com.minehub.minecraftmanager.admin.common.domain.enums.EnableStatus;
import com.minehub.minecraftmanager.admin.core.infrastructure.persistence.entity.CoreEntity;
import com.minehub.minecraftmanager.admin.core.interfaces.assembler.CoreAssembler;
import com.minehub.minecraftmanager.admin.instance.domain.enums.InstanceGameDifficulty;
import com.minehub.minecraftmanager.admin.instance.domain.enums.InstanceGameMode;
import com.minehub.minecraftmanager.admin.instance.domain.enums.InstanceStatus;
import com.minehub.minecraftmanager.admin.instance.infrastructure.persistence.entity.InstanceEntity;
import com.minehub.minecraftmanager.admin.instance.interfaces.dto.InstanceCreateDTO;
import com.minehub.minecraftmanager.admin.instance.interfaces.dto.InstanceUpdateDTO;
import com.minehub.minecraftmanager.admin.instance.interfaces.vo.InstanceVO;
import com.minehub.minecraftmanager.admin.java.infrastructure.persistence.entity.JavaEntity;
import com.minehub.minecraftmanager.admin.java.interfaces.assembler.JavaAssembler;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

/**
 * 实例请求和响应数据转换
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Component
@RequiredArgsConstructor
public class InstanceAssembler {

    private final ObjectMapper objectMapper;

    /**
     * 将创建请求转换为实例实体
     *
     * @param dto   创建实例请求
     * @param core  核心实体
     * @param java  Java 环境实体
     * @return      实例实体
     */
    public InstanceEntity toEntity(InstanceCreateDTO dto, CoreEntity core, JavaEntity java) {
        return InstanceEntity.builder()
            .instanceCoreId(core.getId())
            .instanceJavaId(java.getId())
            .instanceName(dto.name())
            .instanceMinMemoryMb(dto.minMemoryMb())
            .instanceMaxMemoryMb(dto.maxMemoryMb())
            .instanceJvmArguments(objectMapper.writeValueAsString(dto.jvmArguments()))
            .instanceAddress(dto.instanceAddress())
            .instancePort(dto.instancePort())
            .instanceMaxPlayers(dto.maxPlayers())
            .instanceGameDifficulty(InstanceGameDifficulty.findByValue(dto.gameDifficulty()))
            .instanceGameMode(InstanceGameMode.findByValue(dto.gameMode()))
            .instanceWhitelistMode(EnableStatus.findByCode(dto.whitelistMode()))
            .instanceOnlineMode(EnableStatus.findByCode(dto.onlineMode()))
            .instanceStatus(InstanceStatus.STOPPED)
            .build();
    }

    /**
     * 将更新请求应用到实例实体
     *
     * @param dto       更新实例请求
     * @param entity    实例实体
     * @return          更新后的实例实体
     */
    public InstanceEntity toEntity(InstanceUpdateDTO dto, InstanceEntity entity) {
        entity.setInstanceName(dto.name());
        entity.setInstanceMinMemoryMb(dto.minMemoryMb());
        entity.setInstanceMaxMemoryMb(dto.maxMemoryMb());
        entity.setInstanceJvmArguments(objectMapper.writeValueAsString(dto.jvmArguments()));
        entity.setInstanceAddress(dto.instanceAddress());
        entity.setInstancePort(dto.instancePort());
        entity.setInstanceMaxPlayers(dto.maxPlayers());
        entity.setInstanceGameDifficulty(InstanceGameDifficulty.findByValue(dto.gameDifficulty()));
        entity.setInstanceGameMode(InstanceGameMode.findByValue(dto.gameMode()));
        entity.setInstanceWhitelistMode(EnableStatus.findByCode(dto.whitelistMode()));
        entity.setInstanceOnlineMode(EnableStatus.findByCode(dto.onlineMode()));
        return entity;
    }

    /**
     * 将实例及关联数据转换为响应
     *
     * @param entity    实例实体
     * @param core      核心实体
     * @param java      Java 环境实体
     * @return          实例详情响应
     */
    public InstanceVO toVO(InstanceEntity entity, CoreEntity core, JavaEntity java) {
        return InstanceVO.builder()
            .id(entity.getId().toString())
            .instanceGroupId(entity.getInstanceGroupId() == null ? null : entity.getInstanceGroupId().toString())
            .instanceCoreId(entity.getInstanceCoreId().toString())
            .instanceJavaId(entity.getInstanceJavaId().toString())
            .instanceName(entity.getInstanceName())
            .instanceWorkingDirectory(entity.getInstanceWorkingDirectory())
            .instanceMinMemoryMb(entity.getInstanceMinMemoryMb())
            .instanceMaxMemoryMb(entity.getInstanceMaxMemoryMb())
            .instanceJvmArguments(objectMapper.readValue(entity.getInstanceJvmArguments(), new TypeReference<List<String>>() {}))
            .instanceAddress(entity.getInstanceAddress())
            .instancePort(entity.getInstancePort())
            .instanceMaxPlayers(entity.getInstanceMaxPlayers())
            .instanceGameDifficulty(entity.getInstanceGameDifficulty().getValue())
            .instanceGameMode(entity.getInstanceGameMode().getValue())
            .instanceWhitelistMode(entity.getInstanceWhitelistMode().getCode())
            .instanceOnlineMode(entity.getInstanceOnlineMode().getCode())
            .instanceStatus(entity.getInstanceStatus().getCode())
            .core(CoreAssembler.toVO(core))
            .java(JavaAssembler.toVO(java))
            .createTime(entity.getCreateTime())
            .updateTime(entity.getUpdateTime())
            .build();
    }
}
