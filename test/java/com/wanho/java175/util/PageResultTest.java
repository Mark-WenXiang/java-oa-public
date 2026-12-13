package com.wanho.java175.util;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class PageResultTest {

    @Test
    public void calculatesPagesAndOffsets() {
        PageResult<String> page = new PageResult<>(2, 10, 25, Arrays.asList("a"));
        assertEquals(3, page.getTotalPages());
        assertEquals(10, page.getOffset());
        assertTrue(page.isHasPrev());
        assertTrue(page.isHasNext());
    }

    @Test
    public void clampsPageNumber() {
        PageResult<String> high = new PageResult<>(99, 10, 25, Collections.<String>emptyList());
        assertEquals(3, high.getPageNo());
        assertFalse(high.isHasNext());

        PageResult<String> low = new PageResult<>(0, 10, 25, Collections.<String>emptyList());
        assertEquals(1, low.getPageNo());
        assertFalse(low.isHasPrev());
    }

    @Test
    public void handlesEmptyResult() {
        PageResult<String> empty = new PageResult<>(1, 10, 0, null);
        assertEquals(0, empty.getTotalPages());
        assertFalse(empty.isHasNext());
        assertTrue(empty.getList().isEmpty());
    }
}
