package com.minehub.minecraftmanager.admin.instance.domain.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.minehub.minecraftmanager.admin.common.domain.enums.ResultCode;
import com.minehub.minecraftmanager.admin.common.domain.exception.BusinessException;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 定义服务端游戏难度
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Getter
@RequiredArgsConstructor
public enum InstanceGameDifficulty {

    PEACEFUL("peaceful", "和平"),
    EASY("easy", "简单"),
    NORMAL("normal", "普通"),
    HARD("hard", "困难");

    @EnumValue
    private final String value;       // 配置文件中的值
    private final String description; // 显示名称

    /**
     * 根据配置值查找游戏难度
     *
     * @param value 配置文件中的值
     * @return 游戏难度
     */
    public static InstanceGameDifficulty findByValue(String value) {
        for (InstanceGameDifficulty difficulty : values()) if (difficulty.value.equals(value)) return difficulty;
        throw new BusinessException(ResultCode.BAD_REQUEST, "不支持的游戏难度");
    }
}
