package com.minehub.minecraftmanager.admin.instance.interfaces.validation.validator;

import com.minehub.minecraftmanager.admin.instance.interfaces.dto.InstanceCreateDTO;
import com.minehub.minecraftmanager.admin.instance.interfaces.dto.InstanceUpdateDTO;
import com.minehub.minecraftmanager.admin.instance.interfaces.validation.annotation.ValidMemoryRange;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/**
 * 校验实例最大内存不能小于最小内存
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

public class MemoryRangeValidator implements ConstraintValidator<ValidMemoryRange, Object> {

    /**
     * 校验实例内存范围
     *
     * @param value   待校验的请求
     * @param context 校验上下文
     */
    @Override
    public boolean isValid(Object value, ConstraintValidatorContext context) {
        if (value == null) return true;

        Integer minMemoryMb;
        Integer maxMemoryMb;

        if (value instanceof InstanceCreateDTO dto) {
            minMemoryMb = dto.minMemoryMb();
            maxMemoryMb = dto.maxMemoryMb();
        } else if (value instanceof InstanceUpdateDTO dto) {
            minMemoryMb = dto.minMemoryMb();
            maxMemoryMb = dto.maxMemoryMb();
        } else {
            return false;
        }

        return minMemoryMb == null || maxMemoryMb == null || maxMemoryMb >= minMemoryMb;
    }
}
