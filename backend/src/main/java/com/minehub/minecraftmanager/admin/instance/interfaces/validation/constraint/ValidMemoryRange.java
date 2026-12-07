package com.minehub.minecraftmanager.admin.instance.interfaces.validation.constraint;

import com.minehub.minecraftmanager.admin.instance.interfaces.validation.validator.MemoryRangeValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.Retention;
import java.lang.annotation.Target;

import static java.lang.annotation.ElementType.ANNOTATION_TYPE;
import static java.lang.annotation.ElementType.TYPE;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

/**
 * 校验实例最小和最大内存范围
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Documented
@Retention(RUNTIME)
@Target({TYPE, ANNOTATION_TYPE})
@Constraint(validatedBy = MemoryRangeValidator.class)
public @interface ValidMemoryRange {

    String message() default "最小内存不能大于最大内存";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
