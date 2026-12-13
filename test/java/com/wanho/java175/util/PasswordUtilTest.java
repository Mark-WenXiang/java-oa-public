package com.wanho.java175.util;

import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class PasswordUtilTest {

    @Test
    public void hashesAndChecksPassword() {
        String hash = PasswordUtil.hash("123456");
        assertTrue(hash.startsWith("$2"));
        assertTrue(PasswordUtil.check("123456", hash));
        assertFalse(PasswordUtil.check("bad-password", hash));
    }

    @Test
    public void rejectsEmptyPassword() {
        assertFalse(PasswordUtil.check("", ""));
        assertFalse(PasswordUtil.check(null, "value"));
        assertFalse(PasswordUtil.check("value", null));
    }

    @Test
    public void supportsLegacyPlaintextStorage() {
        assertTrue(PasswordUtil.check("legacy", "legacy"));
    }
}
