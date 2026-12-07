package com.minehub.minecraftmanager.admin.instance.interfaces.validation.validator;

import com.minehub.minecraftmanager.admin.instance.interfaces.dto.InstanceSaveDTO;
import com.minehub.minecraftmanager.admin.instance.interfaces.validation.constraint.ValidMemoryRange;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/**
 * 校验实例最小内存不超过最大内存
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

public class MemoryRangeValidator implements ConstraintValidator<ValidMemoryRange, InstanceSaveDTO> {

    /**
     * 校验实例内存上下限关系
     *
     * @param value   实例保存请求
     * @param context 校验上下文
     */
    @Override
    public boolean isValid(InstanceSaveDTO value, ConstraintValidatorContext context) {
        if (value == null || value.getMinMemoryMb() == null || value.getMaxMemoryMb() == null) return true;
        if (value.getMinMemoryMb() <= value.getMaxMemoryMb()) return true;

        context.disableDefaultConstraintViolation();
        context.buildConstraintViolationWithTemplate(context.getDefaultConstraintMessageTemplate())
            .addPropertyNode("maxMemoryMb")
            .addConstraintViolation();
        return false;
    }
}
