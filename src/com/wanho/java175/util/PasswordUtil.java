package com.wanho.java175.util;

import org.mindrot.jbcrypt.BCrypt;

/**
 * 密码加密工具：使用 BCrypt 对明文密码进行哈希存储与校验。
 *
 * 向后兼容策略：历史库中可能仍存在明文密码，{@link #check(String, String)}
 * 在存储值不是 BCrypt 哈希（不以 "$2" 开头）时退化为明文比对，
 * 保证存量用户可正常登录；一旦其修改密码即会以哈希形式落库。
 */
public final class PasswordUtil {

    private PasswordUtil() {
    }

    /**
     * 对明文密码生成 BCrypt 哈希。
     * 空值原样返回，以兼容"未填写密码"等可选场景，避免覆盖为空哈希。
     */
    public static String hash(String plain) {
        if (plain == null || plain.isEmpty()) {
            return plain;
        }
        return BCrypt.hashpw(plain, BCrypt.gensalt());
    }

    /**
     * 校验明文是否匹配存储值。
     *
     * @param plain  用户输入的明文
     * @param stored 数据库存储的值（可能是 BCrypt 哈希，也可能是旧明文）
     */
    public static boolean check(String plain, String stored) {
        if (plain == null || plain.isEmpty() || stored == null || stored.isEmpty()) {
            return false;
        }
        if (stored.startsWith("$2")) {
            return BCrypt.checkpw(plain, stored);
        }
        return stored.equals(plain);
    }
}
