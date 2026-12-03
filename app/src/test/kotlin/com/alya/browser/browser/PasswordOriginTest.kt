package com.alya.browser.browser

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PasswordOriginTest {
    @Test
    fun normalizesHttpsOrigins() {
        assertEquals("https://example.com", PasswordStore.normalizeLoginOrigin("https://Example.com/login"))
        assertEquals("https://example.com", PasswordStore.normalizeLoginOrigin("Example.com."))
        assertEquals("https://example.com:8443", PasswordStore.normalizeLoginOrigin("https://example.com:8443/path"))
    }

    @Test
    fun rejectsInsecureAndAmbiguousOrigins() {
        assertNull(PasswordStore.normalizeLoginOrigin("http://example.com"))
        assertNull(PasswordStore.normalizeLoginOrigin("https://user:pass@example.com"))
        assertNull(PasswordStore.normalizeLoginOrigin("not a url"))
        assertNull(PasswordStore.normalizeLoginOrigin(""))
    }
}
