package com.alya.browser.browser

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SiteBlocklistTest {
    @Test
    fun normalizesHostsForBlocking() {
        assertEquals("example.com", normalizeBlockHost("https://Example.COM/path"))
        assertEquals("example.com", normalizeBlockHost("Example.com."))
        assertEquals("sub.example.com", normalizeBlockHost("sub.example.com:8443"))
        assertEquals("example.com", normalizeBlockHost("example.com"))
        assertNull(normalizeBlockHost("ftp://example.com"))
        assertNull(normalizeBlockHost(""))
        assertNull(normalizeBlockHost("not a url"))
    }

    @Test
    fun matchesExactHostAndSubdomainsOnly() {
        val blocked = listOf("example.com", "youtube.com")
        assertTrue(isHostBlocked("example.com", blocked))
        assertTrue(isHostBlocked("www.example.com", blocked))
        assertTrue(isHostBlocked("m.youtube.com", blocked))
        assertFalse(isHostBlocked("evilexample.com", blocked))
        assertFalse(isHostBlocked("example.com.evil.com", blocked))
        assertFalse(isHostBlocked("example.org", blocked))
    }

    @Test
    fun roundTripsBlockedHosts() {
        val encoded = encodeBlockedHosts(
            listOf("https://Example.com", "sub.example.com:8443"),
        )
        assertEquals(
            listOf("example.com", "sub.example.com"),
            decodeBlockedHosts(encoded),
        )
    }

    @Test
    fun decodeDropsInvalidEntries() {
        val encoded = encodeBlockedHosts(listOf("example.com"))
        val raw = "$encoded\n!!!\n${encodeBlockFieldForTest("not a url")}"

        assertEquals(listOf("example.com"), decodeBlockedHosts(raw))
    }

    @Test
    fun decodeHandlesBlankInput() {
        assertTrue(decodeBlockedHosts(null).isEmpty())
        assertTrue(decodeBlockedHosts("").isEmpty())
    }

    @Test
    fun verifiesPasswordRecords() {
        val salt = newPasswordSalt()
        val record = encodePasswordRecord(salt, hashPassword("hunter2", salt))

        assertTrue(verifyPasswordRecord(record, "hunter2"))
        assertFalse(verifyPasswordRecord(record, "hunter3"))
        assertFalse(verifyPasswordRecord("malformed", "hunter2"))
    }

    private fun encodeBlockFieldForTest(value: String): String =
        java.util.Base64.getUrlEncoder()
            .withoutPadding()
            .encodeToString(value.toByteArray(Charsets.UTF_8))
}
