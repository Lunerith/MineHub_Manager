package com.minehub.minecraftmanager.admin.instance.interfaces.validation.validator;

import com.minehub.minecraftmanager.admin.instance.interfaces.validation.annotation.ValidIPv4;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.regex.Pattern;

/**
 * 校验 IPv4 地址格式
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

public class IPv4Validator implements ConstraintValidator<ValidIPv4, String> {

    private static final Pattern IPV4_PATTERN = Pattern.compile("^(25[0-5]|2[0-4]\\d|1\\d{2}|[1-9]?\\d)" + "(\\.(25[0-5]|2[0-4]\\d|1\\d{2}|[1-9]?\\d)){3}$");

    /**
     * 校验 IPv4 地址
     *
     * @param value   待校验的地址
     * @param context 校验上下文
     * @return 是否为有效的 IPv4 地址
     */
    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        return value == null || IPV4_PATTERN.matcher(value).matches();
    }
}
