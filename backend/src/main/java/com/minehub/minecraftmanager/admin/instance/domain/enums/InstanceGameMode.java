package com.minehub.minecraftmanager.admin.instance.domain.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.minehub.minecraftmanager.admin.common.domain.enums.ResultCode;
import com.minehub.minecraftmanager.admin.common.domain.exception.BusinessException;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import java.util.Locale;

/**
 * 定义服务端默认游戏模式
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Getter
@RequiredArgsConstructor
public enum InstanceGameMode {

    SURVIVAL("SURVIVAL", "生存"),
    CREATIVE("CREATIVE", "创造"),
    ADVENTURE("ADVENTURE", "冒险"),
    SPECTATOR("SPECTATOR", "旁观");

    @EnumValue
    private final String code;        // 业务编码
    private final String description; // 显示名称

    /** 获取配置文件中的值 */
    public String getValue() { return code.toLowerCase(Locale.ROOT); }

    /**
     * 根据编码查找
     *
     * @param code 业务编码
     * @return 枚举值
     */
    public static InstanceGameMode findByCode(String code) {
        for (InstanceGameMode item : values()) if (item.code.equals(code)) return item;
        throw new BusinessException(ResultCode.BAD_REQUEST, "不支持的游戏模式");
    }

    /**
     * 根据配置值查找游戏模式
     *
     * @param value 配置文件中的值
     * @return 游戏模式
     */
    public static InstanceGameMode findByValue(String value) {
        for (InstanceGameMode mode : values()) if (mode.getValue().equals(value)) return mode;
        throw new BusinessException(ResultCode.BAD_REQUEST, "不支持的游戏模式");
    }
}
