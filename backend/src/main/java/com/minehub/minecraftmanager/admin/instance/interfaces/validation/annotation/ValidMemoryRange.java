package com.minehub.minecraftmanager.admin.instance.interfaces.validation.annotation;

import com.minehub.minecraftmanager.admin.instance.interfaces.validation.validator.MemoryRangeValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 校验实例内存范围
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = MemoryRangeValidator.class)
public @interface ValidMemoryRange {

    String message() default "最大内存不能小于最小内存";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
