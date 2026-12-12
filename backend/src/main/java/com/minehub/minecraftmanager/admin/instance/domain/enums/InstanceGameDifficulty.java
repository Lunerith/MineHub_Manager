package com.minehub.minecraftmanager.admin.instance.domain.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.minehub.minecraftmanager.admin.common.domain.enums.ResultCode;
import com.minehub.minecraftmanager.admin.common.domain.exception.BusinessException;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import java.util.Locale;

/**
 * 定义服务端游戏难度
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Getter
@RequiredArgsConstructor
public enum InstanceGameDifficulty {

    PEACEFUL("PEACEFUL", "和平"),
    EASY("EASY", "简单"),
    NORMAL("NORMAL", "普通"),
    HARD("HARD", "困难");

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
    public static InstanceGameDifficulty findByCode(String code) {
        for (InstanceGameDifficulty item : values()) if (item.code.equals(code)) return item;
        throw new BusinessException(ResultCode.BAD_REQUEST, "不支持的游戏难度");
    }

    /**
     * 根据配置值查找游戏难度
     *
     * @param value 配置文件中的值
     * @return 游戏难度
     */
    public static InstanceGameDifficulty findByValue(String value) {
        for (InstanceGameDifficulty difficulty : values()) if (difficulty.getValue().equals(value)) return difficulty;
        throw new BusinessException(ResultCode.BAD_REQUEST, "不支持的游戏难度");
    }
}
