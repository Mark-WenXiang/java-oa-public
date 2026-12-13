package com.wanho.java175.util;

import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.function.Supplier;

/**
 * 统一缓存封装：JSON 序列化、命名空间 key、cache-aside，Redis 故障时自动回源。
 */
@Slf4j
public final class CacheUtil {
    private static final String PREFIX = "oa";

    private CacheUtil() {
    }

    public static String key(String namespace, Object... parts) {
        StringBuilder builder = new StringBuilder(PREFIX).append(':').append(namespace);
        if (parts != null) {
            for (Object part : parts) {
                if (part != null) {
                    builder.append(':').append(part);
                }
            }
        }
        return builder.toString();
    }

    public static <T> T get(String key, Class<T> type) {
        if (!RedisUtil.isAvailable()) {
            return null;
        }
        String json = RedisUtil.get(key);
        if (json == null) {
            return null;
        }
        try {
            return JSON.parseObject(json, type);
        } catch (Exception e) {
            log.warn("缓存反序列化失败，按未命中处理: {}", e.toString());
            return null;
        }
    }

    public static <T> List<T> getList(String key, Class<T> type) {
        if (!RedisUtil.isAvailable()) {
            return null;
        }
        String json = RedisUtil.get(key);
        if (json == null) {
            return null;
        }
        try {
            return JSON.parseArray(json, type);
        } catch (Exception e) {
            log.warn("缓存列表反序列化失败，按未命中处理: {}", e.toString());
            return null;
        }
    }

    public static void put(String key, Object value, int ttlSeconds) {
        if (!RedisUtil.isAvailable() || value == null) {
            return;
        }
        try {
            RedisUtil.set(key, JSON.toJSONString(value), ttlSeconds);
        } catch (Exception e) {
            log.warn("缓存写入失败: {}", e.toString());
        }
    }

    public static void delete(String key) {
        RedisUtil.delete(key);
    }

    public static <T> List<T> getOrLoadList(String key, Class<T> type, int ttlSeconds, Supplier<List<T>> loader) {
        List<T> cached = getList(key, type);
        if (cached != null) {
            return cached;
        }
        List<T> loaded = loader.get();
        if (loaded != null) {
            put(key, loaded, ttlSeconds);
        }
        return loaded;
    }
}
