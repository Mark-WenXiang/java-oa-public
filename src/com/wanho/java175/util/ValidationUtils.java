package com.wanho.java175.util;

import java.util.regex.Pattern;

/**
 * 轻量参数校验：失败时抛出 {@link AppException}(400)，由统一异常过滤器返回可读提示。
 */
public final class ValidationUtils {
    private static final Pattern PHONE = Pattern.compile("^1[3-9]\\d{9}$");

    private ValidationUtils() {
    }

    public static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    public static String trimToEmpty(String value) {
        return value == null ? "" : value.trim();
    }

    public static String requireText(String value, String field) {
        if (isBlank(value)) {
            throw new AppException(400, field + "不能为空");
        }
        return value.trim();
    }

    public static String maxLength(String value, int max, String field) {
        String text = trimToEmpty(value);
        if (text.length() > max) {
            throw new AppException(400, field + "不能超过 " + max + " 个字符");
        }
        return text;
    }

    public static String requirePhone(String value, String field) {
        String phone = requireText(value, field);
        if (!PHONE.matcher(phone).matches()) {
            throw new AppException(400, field + "格式不正确");
        }
        return phone;
    }
}
