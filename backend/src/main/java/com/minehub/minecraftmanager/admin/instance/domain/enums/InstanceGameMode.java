package com.minehub.minecraftmanager.admin.instance.domain.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.minehub.minecraftmanager.admin.common.domain.enums.ResultCode;
import com.minehub.minecraftmanager.admin.common.domain.exception.BusinessException;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 定义服务端默认游戏模式
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Getter
@RequiredArgsConstructor
public enum InstanceGameMode {

    SURVIVAL("survival", "生存"),
    CREATIVE("creative", "创造"),
    ADVENTURE("adventure", "冒险"),
    SPECTATOR("spectator", "旁观");

    @EnumValue
    private final String value;       // 配置文件中的值
    private final String description; // 显示名称

    /**
     * 根据配置值查找游戏模式
     *
     * @param value 配置文件中的值
     * @return 游戏模式
     */
    public static InstanceGameMode findByValue(String value) {
        for (InstanceGameMode mode : values()) if (mode.value.equals(value)) return mode;
        throw new BusinessException(ResultCode.BAD_REQUEST, "不支持的游戏模式");
    }
}
