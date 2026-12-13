package com.wanho.java175.util;

/**
 * 登录失败限流：基于 Redis 记录每个账号的连续失败次数，
 * 达到阈值后锁定账号一段时间，防止密码被暴力破解。
 *
 * 容错策略：Redis 不可用时所有方法降级为"不锁定 / 不计数"，
 * 保证登录主流程不受缓存故障影响（fail-open）。
 */
public final class LoginRateLimiter {

    /** 允许的最大连续失败次数 */
    public static final int MAX_ATTEMPTS = 5;
    /** 触发锁定后的锁定时长（分钟） */
    public static final int LOCK_MINUTES = 5;
    /** 失败计数的时间窗口（分钟），窗口内累计 */
    private static final int FAIL_WINDOW_MINUTES = 5;

    private static final String FAIL_KEY_PREFIX = "login:fail:";
    private static final String LOCK_KEY_PREFIX = "login:lock:";

    private LoginRateLimiter() {
    }

    /** 账号当前是否被锁定 */
    public static boolean isLocked(String userid) {
        if (userid == null || userid.isEmpty()) {
            return false;
        }
        try {
            return RedisUtil.get(LOCK_KEY_PREFIX + userid) != null;
        } catch (Throwable e) {
            // Redis 故障或类初始化失败时降级：不锁定、不计数，保证登录主流程可用
            return false;
        }
    }

    /**
     * 记录一次失败，返回累计失败次数（窗口内）。
     * 达到阈值时自动写入锁定标记。
     */
    public static int recordFailure(String userid) {
        if (userid == null || userid.isEmpty()) {
            return 0;
        }
        try {
            Integer count = RedisUtil.get(FAIL_KEY_PREFIX + userid);
            int c = (count == null) ? 1 : count + 1;
            RedisUtil.set(FAIL_KEY_PREFIX + userid, c, FAIL_WINDOW_MINUTES);
            if (c >= MAX_ATTEMPTS) {
                RedisUtil.set(LOCK_KEY_PREFIX + userid, 1, LOCK_MINUTES);
            }
            return c;
        } catch (Throwable e) {
            // Redis 故障或类初始化失败时降级：不锁定、不计数，保证登录主流程可用
            return 0;
        }
    }

    /** 登录成功后清除失败计数与锁定标记 */
    public static void clear(String userid) {
        if (userid == null || userid.isEmpty()) {
            return;
        }
        try {
            RedisUtil.delete(FAIL_KEY_PREFIX + userid);
            RedisUtil.delete(LOCK_KEY_PREFIX + userid);
        } catch (Throwable e) {
            // Redis 故障或类初始化失败时降级：不锁定、不计数，保证登录主流程可用
            // 忽略：清除失败不影响登录成功
        }
    }

    /** 剩余可尝试次数（用于提示）；已锁定或计数异常时返回 0 */
    public static int remainingAttempts(String userid) {
        if (isLocked(userid)) {
            return 0;
        }
        try {
            Integer count = RedisUtil.get(FAIL_KEY_PREFIX + userid);
            int used = (count == null) ? 0 : count;
            int left = MAX_ATTEMPTS - used;
            return left < 0 ? 0 : left;
        } catch (Throwable e) {
            // Redis 故障或类初始化失败时降级：不锁定、不计数，保证登录主流程可用
            return 0;
        }
    }
}
