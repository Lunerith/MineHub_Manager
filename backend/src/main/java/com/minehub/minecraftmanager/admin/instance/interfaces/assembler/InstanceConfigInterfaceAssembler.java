package com.minehub.minecraftmanager.admin.instance.interfaces.assembler;

import com.minehub.minecraftmanager.admin.instance.application.input.InstanceConfigInput;
import com.minehub.minecraftmanager.admin.instance.application.output.InstanceConfigOutput;
import com.minehub.minecraftmanager.admin.instance.domain.enums.InstanceType;
import com.minehub.minecraftmanager.admin.instance.domain.model.InstanceConfig;
import com.minehub.minecraftmanager.admin.instance.domain.exception.InstanceConfigValidationException;
import com.minehub.minecraftmanager.admin.instance.interfaces.dto.InstanceSaveDTO;
import com.minehub.minecraftmanager.admin.instance.interfaces.dto.InstanceCreateDTO;
import com.minehub.minecraftmanager.admin.instance.interfaces.vo.InstanceDetailVO;
import com.minehub.minecraftmanager.admin.instance.interfaces.vo.InstanceListVO;
import lombok.experimental.UtilityClass;

/**
 * 转换单例服接口 DTO, 应用输入和响应 VO
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@UtilityClass
public class InstanceConfigInterfaceAssembler {

    /**
     * 转换创建请求中的核心 ID
     *
     * @param dto 单例服创建请求
     */
    public Long toCoreId(InstanceCreateDTO dto) {
        try {
            return Long.valueOf(dto.getCoreId());
        } catch (NumberFormatException exception) {
            throw new InstanceConfigValidationException("核心 ID 无效");
        }
    }

    /**
     * 将接口请求 DTO 转换为应用输入
     *
     * @param dto 单例服保存请求
     */
    public InstanceConfigInput toInput(InstanceSaveDTO dto) {
        return new InstanceConfigInput(
                dto.getName(),
                dto.getMinMemoryMb(),
                dto.getMaxMemoryMb(),
                dto.getJvmArguments(),
                dto.getPort(),
                dto.getMaxPlayers(),
                dto.getEnableWhitelist(),
                dto.getOnlineMode()
        );
    }

    /**
     * 将应用层查询结果转换为列表响应
     *
     * @param output 单例服配置查询结果
     */
    public InstanceListVO toListVO(InstanceConfigOutput output) {
        InstanceConfig instanceConfig = output.config();
        InstanceListVO vo = new InstanceListVO();
        vo.setId(String.valueOf(instanceConfig.getId()));
        vo.setName(instanceConfig.getName());
        vo.setCoreId(instanceConfig.getCoreId().toString());
        vo.setType(InstanceType.SINGLE.getCode());
        vo.setGameVersion(instanceConfig.getGameVersion());
        vo.setCoreType(instanceConfig.getCoreType().getCode());
        vo.setMinMemoryMb(instanceConfig.getMinMemoryMb());
        vo.setMaxMemoryMb(instanceConfig.getMaxMemoryMb());
        vo.setPort(instanceConfig.getPort());
        vo.setMaxPlayers(instanceConfig.getMaxPlayers());
        vo.setRunStatus(output.runStatus().getCode());
        return vo;
    }

    /**
     * 将应用层查询结果转换为详情响应
     *
     * @param output 单例服配置查询结果
     */
    public InstanceDetailVO toDetailVO(InstanceConfigOutput output) {
        InstanceConfig instanceConfig = output.config();
        InstanceDetailVO vo = new InstanceDetailVO();
        vo.setId(String.valueOf(instanceConfig.getId()));
        vo.setName(instanceConfig.getName());
        vo.setCoreId(instanceConfig.getCoreId().toString());
        vo.setType(InstanceType.SINGLE.getCode());
        vo.setGameVersion(instanceConfig.getGameVersion());
        vo.setCoreType(instanceConfig.getCoreType().getCode());
        vo.setCoreName(instanceConfig.getCoreName());
        vo.setWorkingDirectory(output.workingDirectory());
        vo.setMinMemoryMb(instanceConfig.getMinMemoryMb());
        vo.setMaxMemoryMb(instanceConfig.getMaxMemoryMb());
        vo.setJvmArguments(instanceConfig.getJvmArguments());
        vo.setPort(instanceConfig.getPort());
        vo.setMaxPlayers(instanceConfig.getMaxPlayers());
        vo.setEnableWhitelist(instanceConfig.getEnableWhitelist().getCode());
        vo.setOnlineMode(instanceConfig.getOnlineMode().getCode());
        vo.setRunStatus(output.runStatus().getCode());
        vo.setCreateTime(instanceConfig.getCreateTime());
        vo.setUpdateTime(instanceConfig.getUpdateTime());
        return vo;
    }
}
