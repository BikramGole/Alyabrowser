package com.alya.browser.browser

import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import org.mozilla.geckoview.ContentBlocking
import org.mozilla.geckoview.GeckoRuntimeSettings

enum class CookiePolicy(
    val label: String,
    val description: String,
    val geckoValue: Int,
) {
    BLOCK_THIRD_PARTY(
        "Block third-party",
        "Block cross-site cookies and isolate the rest",
        ContentBlocking.CookieBehavior.ACCEPT_FIRST_PARTY_AND_ISOLATE_OTHERS,
    ),
    BLOCK_TRACKERS(
        "Block trackers",
        "Allow cookies except from known trackers",
        ContentBlocking.CookieBehavior.ACCEPT_NON_TRACKERS,
    ),
    ALLOW_ALL(
        "Allow all",
        "Accept cookies from every site",
        ContentBlocking.CookieBehavior.ACCEPT_ALL,
    ),
    BLOCK_ALL(
        "Block all",
        "Reject all cookies",
        ContentBlocking.CookieBehavior.ACCEPT_NONE,
    ),
    ;

    companion object {
        fun fromId(id: String?): CookiePolicy = entries.firstOrNull { it.name == id } ?: BLOCK_THIRD_PARTY
    }
}

enum class HttpsOnlySetting(
    val label: String,
    val description: String,
    val geckoValue: Int,
) {
    ALL_WINDOWS(
        "All windows",
        "Upgrade or block insecure connections everywhere",
        GeckoRuntimeSettings.HTTPS_ONLY,
    ),
    PRIVATE_ONLY(
        "Private tabs",
        "Apply HTTPS-Only Mode to incognito tabs",
        GeckoRuntimeSettings.HTTPS_ONLY_PRIVATE,
    ),
    OFF(
        "Off",
        "Allow HTTP connections",
        GeckoRuntimeSettings.ALLOW_ALL,
    ),
    ;

    companion object {
        fun fromId(id: String?): HttpsOnlySetting = entries.firstOrNull { it.name == id } ?: ALL_WINDOWS
    }
}

enum class SecureDnsSetting(
    val label: String,
    val description: String,
    val geckoMode: Int,
) {
    FALLBACK(
        "Fallback",
        "Use encrypted DNS when available",
        GeckoRuntimeSettings.TRR_MODE_FIRST,
    ),
    STRICT(
        "Strict",
        "Require encrypted DNS for every lookup",
        GeckoRuntimeSettings.TRR_MODE_ONLY,
    ),
    OFF(
        "Off",
        "Use the system resolver",
        GeckoRuntimeSettings.TRR_MODE_OFF,
    ),
    ;

    companion object {
        fun fromId(id: String?): SecureDnsSetting = entries.firstOrNull { it.name == id } ?: FALLBACK
    }
}

data class ClearBrowsingDataOptions(
    val history: Boolean = true,
    val cache: Boolean = true,
    val cookies: Boolean = true,
    val downloads: Boolean = false,
) {
    val hasSelection: Boolean
        get() = history || cache || cookies || downloads
}

class PrivacySettings(private val prefs: SharedPreferences) {
    var cookiePolicy by mutableStateOf(
        CookiePolicy.fromId(prefs.getString(KEY_COOKIE_POLICY, null)),
    )
        private set

    var httpsOnly by mutableStateOf(
        HttpsOnlySetting.fromId(prefs.getString(KEY_HTTPS_ONLY, null)),
    )
        private set

    var doNotTrack by mutableStateOf(prefs.getBoolean(KEY_DO_NOT_TRACK, true))
        private set

    var secureDns by mutableStateOf(
        SecureDnsSetting.fromId(prefs.getString(KEY_SECURE_DNS, null)),
    )
        private set

    fun updateCookiePolicy(value: CookiePolicy) {
        if (cookiePolicy == value) return
        cookiePolicy = value
        prefs.edit().putString(KEY_COOKIE_POLICY, value.name).apply()
    }

    fun updateHttpsOnly(value: HttpsOnlySetting) {
        if (httpsOnly == value) return
        httpsOnly = value
        prefs.edit().putString(KEY_HTTPS_ONLY, value.name).apply()
    }

    fun updateDoNotTrack(value: Boolean) {
        if (doNotTrack == value) return
        doNotTrack = value
        prefs.edit().putBoolean(KEY_DO_NOT_TRACK, value).apply()
    }

    fun updateSecureDns(value: SecureDnsSetting) {
        if (secureDns == value) return
        secureDns = value
        prefs.edit().putString(KEY_SECURE_DNS, value.name).apply()
    }

    companion object {
        const val SECURE_DNS_PROVIDER = "Cloudflare"
        const val SECURE_DNS_URI = "https://mozilla.cloudflare-dns.com/dns-query"
        private const val KEY_COOKIE_POLICY = "privacy_cookie_policy"
        private const val KEY_HTTPS_ONLY = "privacy_https_only"
        private const val KEY_DO_NOT_TRACK = "privacy_do_not_track"
        private const val KEY_SECURE_DNS = "privacy_secure_dns"
    }
}
