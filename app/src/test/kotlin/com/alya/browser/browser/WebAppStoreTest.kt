package com.alya.browser.browser

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WebAppStoreTest {
    @Test
    fun parsesManifestAndResolvesStartUrl() {
        val manifest = WebAppManifest.fromJson(
            JSONObject(
                """
                {
                  "name": "Example App",
                  "short_name": "Example",
                  "start_url": "/app?mode=standalone",
                  "theme_color": "#112233",
                  "display": "standalone"
                }
                """.trimIndent(),
            ),
            "https://example.com/landing",
        )

        assertEquals("Example", manifest.displayName)
        assertEquals("https://example.com/app?mode=standalone", manifest.startUrl)
        assertEquals("#112233", manifest.themeColor)
        assertEquals("standalone", manifest.display)
    }

    @Test
    fun rejectsUnsafeManifestStartUrl() {
        val manifest = WebAppManifest.fromJson(
            JSONObject("""{"name":"Bad","start_url":"javascript:alert(1)"}"""),
            "https://example.com/",
        )

        assertNull(manifest.startUrl)
    }

    @Test
    fun buildsInstallRequestWithPageFallback() {
        val request = webAppInstallRequest(
            manifest = null,
            pageUrl = "https://example.com/dashboard",
            title = "Dashboard",
        )

        assertEquals("Dashboard", request?.name)
        assertEquals("https://example.com/dashboard", request?.startUrl)
    }

    @Test
    fun roundTripsWebApps() {
        val entries = listOf(
            WebAppEntry(
                id = "one",
                name = "Example App",
                startUrl = "https://example.com/app?mode=standalone",
                themeColor = "#112233",
                installedAt = 20L,
            ),
            WebAppEntry(
                id = "two",
                name = "Wörk — Tools",
                startUrl = "https://example.org/a?b=two%20words",
                themeColor = null,
                installedAt = 10L,
            ),
        )

        assertEquals(entries, decodeWebApps(encodeWebApps(entries)))
    }

    @Test
    fun decodeSkipsMalformedAndUnsafeEntries() {
        val valid = encodeWebApps(
            listOf(WebAppEntry("ok", "OK", "https://example.com", null, 1L)),
        )
        val raw = "not a record\n" +
            "bad\tline\n" +
            "2\t${encodeWebAppFieldForTest("bad-id")}\t${encodeWebAppFieldForTest("Bad")}" +
            "\t${encodeWebAppFieldForTest("javascript:alert(1)")}\t\n" +
            valid

        assertEquals(
            listOf(WebAppEntry("ok", "OK", "https://example.com", null, 1L)),
            decodeWebApps(raw),
        )
    }

    @Test
    fun decodeHandlesBlankInput() {
        assertTrue(decodeWebApps(null).isEmpty())
        assertTrue(decodeWebApps("").isEmpty())
    }

    private fun encodeWebAppFieldForTest(value: String): String =
        java.util.Base64.getUrlEncoder()
            .withoutPadding()
            .encodeToString(value.toByteArray(Charsets.UTF_8))
}
