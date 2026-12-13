package com.wanho.java175.util;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class ValidationUtilsTest {

    @Test
    public void requireTextTrimsValue() {
        assertEquals("admin", ValidationUtils.requireText("  admin  ", "账号"));
    }

    @Test(expected = AppException.class)
    public void requireTextRejectsBlank() {
        ValidationUtils.requireText("   ", "账号");
    }

    @Test
    public void validatesPhone() {
        assertEquals("13800000000", ValidationUtils.requirePhone("13800000000", "手机号"));
    }

    @Test(expected = AppException.class)
    public void rejectsInvalidPhone() {
        ValidationUtils.requirePhone("12345", "手机号");
    }

    @Test(expected = AppException.class)
    public void rejectsTooLongText() {
        ValidationUtils.maxLength("123456", 5, "名称");
    }

    @Test
    public void detectsBlank() {
        assertTrue(ValidationUtils.isBlank(null));
        assertTrue(ValidationUtils.isBlank("  "));
    }
}
