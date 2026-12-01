package com.minehub.minecraftmanager.admin.instance.interfaces.dto;

import com.fasterxml.jackson.annotation.JsonAnySetter;
import com.minehub.minecraftmanager.admin.common.domain.exception.BusinessException;
import com.minehub.minecraftmanager.admin.common.infrastructure.results.ResultCode;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

/**
 * 接收单例服创建和完整更新请求
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Data
public class InstanceSaveDTO {

    // 实例名称
    @NotBlank(message = "实例名称不能为空")
    @Size(max = 100, message = "实例名称长度不能超过 100 个字符")
    private String name;

    // 最小内存, 单位 MB
    @NotNull(message = "最小内存不能为空")
    @Min(value = 1, message = "最小内存不能低于 1 MB")
    private Integer minMemoryMb;

    // 最大内存, 单位 MB
    @NotNull(message = "最大内存不能为空")
    @Min(value = 1, message = "最大内存不能低于 1 MB")
    private Integer maxMemoryMb;

    // JVM 参数列表
    @NotNull(message = "JVM 参数列表不能为空")
    @Size(max = 100, message = "JVM 参数数量不能超过 100 个")
    private List<@NotBlank(message = "JVM 参数不能为空") @Size(max = 255, message = "单个 JVM 参数长度不能超过 255 个字符") String> jvmArguments;

    // 服务端口
    @NotNull(message = "服务端口不能为空")
    @Min(value = 1, message = "服务端口不能小于 1")
    @Max(value = 65535, message = "服务端口不能大于 65535")
    private Integer port;

    // 最大玩家数
    @NotNull(message = "最大玩家数不能为空")
    @Min(value = 1, message = "最大玩家数不能小于 1")
    private Integer maxPlayers;

    // 白名单状态编码
    @NotNull(message = "白名单状态不能为空")
    @Min(value = 0, message = "白名单状态编码不能小于 0")
    @Max(value = 1, message = "白名单状态编码不能大于 1")
    private Integer enableWhitelist;

    // 正版验证状态编码
    @NotNull(message = "正版验证状态不能为空")
    @Min(value = 0, message = "正版验证状态编码不能小于 0")
    @Max(value = 1, message = "正版验证状态编码不能大于 1")
    private Integer onlineMode;

    /**
     * 拒绝不支持的配置字段
     *
     * @param name  请求字段名
     * @param value 请求字段值
     */
    @JsonAnySetter
    public void rejectUnknownField(String name, Object value) {
        throw new BusinessException(ResultCode.BAD_REQUEST, "不支持的实例配置字段: " + name);
    }
}
