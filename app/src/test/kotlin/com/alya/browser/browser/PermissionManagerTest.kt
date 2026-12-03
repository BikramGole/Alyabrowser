package com.alya.browser.browser

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PermissionManagerTest {
    @Test
    fun defaultDecisionsProtectClipboard() {
        assertEquals(PermissionDecision.ASK, PermissionManager.defaultDecision(PermissionKind.CAMERA))
        assertEquals(PermissionDecision.ASK, PermissionManager.defaultDecision(PermissionKind.NOTIFICATIONS))
        assertEquals(PermissionDecision.BLOCK, PermissionManager.defaultDecision(PermissionKind.CLIPBOARD))
    }

    @Test
    fun normalizesHostsForSiteDecisions() {
        assertEquals("example.com", PermissionManager.normalizePermissionHost("https://Example.COM/path"))
        assertEquals("example.com", PermissionManager.normalizePermissionHost("Example.com."))
        assertEquals("sub.example.com", PermissionManager.normalizePermissionHost("sub.example.com:8443"))
        assertNull(PermissionManager.normalizePermissionHost(""))
        assertNull(PermissionManager.normalizePermissionHost("not a url"))
    }

    @Test
    fun roundTripsDefaultDecisions() {
        val defaults = mapOf(
            PermissionKind.CAMERA to PermissionDecision.ALLOW,
            PermissionKind.MICROPHONE to PermissionDecision.BLOCK,
            PermissionKind.LOCATION to PermissionDecision.ASK,
            PermissionKind.CLIPBOARD to PermissionDecision.ALLOW,
        )

        assertEquals(defaults, decodePermissionDefaults(encodePermissionDefaults(defaults)))
    }

    @Test
    fun decodeDropsInvalidDefaultDecisions() {
        val raw = "CAMERA\tALLOW\n" +
            "UNKNOWN\tALLOW\n" +
            "CLIPBOARD\tASK\n" +
            "BROKEN\n"

        assertEquals(
            mapOf(PermissionKind.CAMERA to PermissionDecision.ALLOW),
            decodePermissionDefaults(raw),
        )
    }

    @Test
    fun roundTripsSiteExceptions() {
        val entries = listOf(
            SitePermission("example.com", PermissionKind.CAMERA, PermissionDecision.ALLOW, 20L),
            SitePermission("sub.example.com", PermissionKind.LOCATION, PermissionDecision.BLOCK, 10L),
        )

        assertEquals(entries, decodeSitePermissions(encodeSitePermissions(entries)))
    }

    @Test
    fun decodeDropsInvalidSiteExceptions() {
        val raw = "20\tCAMERA\tALLOW\tZXhhbXBsZS5jb20\n" +
            "broken\tline\n" +
            "10\tCLIPBOARD\tASK\tZXhhbXBsZS5jb20\n"

        assertEquals(
            listOf(SitePermission("example.com", PermissionKind.CAMERA, PermissionDecision.ALLOW, 20L)),
            decodeSitePermissions(raw),
        )
    }

    @Test
    fun decodeHandlesBlankInput() {
        assertTrue(decodePermissionDefaults(null).isEmpty())
        assertTrue(decodeSitePermissions("").isEmpty())
    }
}
