package com.minehub.minecraftmanager.admin.instance.interfaces.validation.annotation;

import com.minehub.minecraftmanager.admin.instance.interfaces.validation.validator.IPv4Validator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 校验 IPv4 地址
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = IPv4Validator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
public @interface ValidIPv4 {

    String message() default "IPv4 地址格式错误";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
