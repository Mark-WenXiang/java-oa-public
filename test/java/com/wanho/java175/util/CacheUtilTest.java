package com.wanho.java175.util;

import org.junit.Test;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.Assert.assertEquals;

public class CacheUtilTest {

    @Test
    public void buildsNamespacedKey() {
        assertEquals("oa:department:all", CacheUtil.key("department", "all"));
        assertEquals("oa:user:1", CacheUtil.key("user", 1));
    }

    @Test
    public void fallsBackToLoaderWhenCacheMisses() {
        String key = CacheUtil.key("test", "fallback", System.nanoTime());
        AtomicInteger calls = new AtomicInteger();
        List<String> result = CacheUtil.getOrLoadList(key, String.class, 60, () -> {
            calls.incrementAndGet();
            return Arrays.asList("loaded");
        });
        assertEquals(1, calls.get());
        assertEquals("loaded", result.get(0));
        CacheUtil.delete(key);
    }
}
