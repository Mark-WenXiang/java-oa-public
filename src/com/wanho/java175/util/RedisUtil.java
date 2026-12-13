package com.wanho.java175.util;

import lombok.extern.slf4j.Slf4j;
import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPool;
import redis.clients.jedis.JedisPoolConfig;

import java.io.InputStream;
import java.util.Properties;

/**
 * 轻量 Redis 客户端：直接使用 JedisPool，不依赖 Spring Data Redis。
 * 连接/读取超时默认 300ms，Redis 故障时快速降级，避免拖慢登录主流程。
 */
@Slf4j
public final class RedisUtil {
    private static final int DEFAULT_TIMEOUT_MS = 300;
    private static final JedisPool POOL = createPool();

    private RedisUtil() {
    }

    private static JedisPool createPool() {
        try (InputStream is = RedisUtil.class.getClassLoader().getResourceAsStream("redis.properties")) {
            if (is == null) {
                log.warn("未找到 redis.properties，Redis 功能降级");
                return null;
            }
            Properties prop = new Properties();
            prop.load(is);

            JedisPoolConfig config = new JedisPoolConfig();
            config.setMaxIdle(parseInt(prop, "redis.maxIdle", 8));
            config.setMaxTotal(parseInt(prop, "redis.maxActive", 16));
            config.setMaxWaitMillis(parseInt(prop, "redis.maxWait", 1000));
            config.setTestOnBorrow(Boolean.parseBoolean(prop.getProperty("redis.testOnBorrow", "true")));

            String host = prop.getProperty("redis.host", "127.0.0.1").trim();
            int port = parseInt(prop, "redis.port", 6379);
            int timeout = parseInt(prop, "redis.timeout", DEFAULT_TIMEOUT_MS);
            String password = prop.getProperty("redis.pass");
            if (password != null && password.isEmpty()) {
                password = null;
            }
            return new JedisPool(config, host, port, timeout, password);
        } catch (Exception e) {
            log.warn("Redis 初始化失败，相关功能降级: {}", e.toString());
            return null;
        }
    }

    private static int parseInt(Properties prop, String key, int defaultValue) {
        String value = prop.getProperty(key);
        if (value == null || value.trim().isEmpty()) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    public static boolean isAvailable() {
        return POOL != null;
    }

    public static String get(String key) {
        if (POOL == null || key == null) {
            return null;
        }
        try (Jedis jedis = POOL.getResource()) {
            return jedis.get(key);
        } catch (Exception e) {
            log.warn("Redis GET 失败，按未命中处理: {}", e.toString());
            return null;
        }
    }

    public static int getInt(String key, int defaultValue) {
        String value = get(key);
        if (value == null) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    public static void set(String key, String value) {
        write(jedis -> jedis.set(key, value));
    }

    public static void set(String key, String value, int expireSeconds) {
        write(jedis -> jedis.setex(key, expireSeconds, value));
    }

    public static void setInt(String key, int value, int expireSeconds) {
        set(key, String.valueOf(value), expireSeconds);
    }

    private static void write(JedisAction action) {
        if (POOL == null) {
            throw new IllegalStateException("Redis 不可用");
        }
        try (Jedis jedis = POOL.getResource()) {
            action.run(jedis);
        } catch (Exception e) {
            throw new IllegalStateException("Redis 写入失败", e);
        }
    }

    public static void delete(String key) {
        if (POOL == null || key == null) {
            return;
        }
        try (Jedis jedis = POOL.getResource()) {
            jedis.del(key);
        } catch (Exception e) {
            log.warn("Redis DEL 失败: {}", e.toString());
        }
    }

    public static boolean exists(String key) {
        if (POOL == null || key == null) {
            return false;
        }
        try (Jedis jedis = POOL.getResource()) {
            return jedis.exists(key);
        } catch (Exception e) {
            log.warn("Redis EXISTS 失败，按不存在处理: {}", e.toString());
            return false;
        }
    }

    @FunctionalInterface
    private interface JedisAction {
        void run(Jedis jedis);
    }
}
