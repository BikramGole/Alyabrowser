package com.alya.browser.browser

import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.net.URI
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/**
 * Password-protected list of blocked sites. Blocked sites are always denied; the password only
 * guards adding or removing entries from the list.
 */
class SiteBlocklist(private val prefs: SharedPreferences) {
    var hosts by mutableStateOf(loadHosts())
        private set

    var hasPassword by mutableStateOf(loadPasswordRecord() != null)
        private set

    fun isBlocked(url: String): Boolean {
        val host = normalizeBlockHost(url) ?: return false
        return isHostBlocked(host, hosts)
    }

    fun add(rawHost: String): Boolean {
        val host = normalizeBlockHost(rawHost) ?: return false
        if (host in hosts) return false
        if (hosts.size >= MAX_BLOCKED_HOSTS) return false
        hosts = (hosts + host).sorted()
        persistHosts()
        return true
    }

    fun remove(rawHost: String): Boolean {
        val host = normalizeBlockHost(rawHost) ?: return false
        if (host !in hosts) return false
        hosts = hosts - host
        persistHosts()
        return true
    }

    fun clear() {
        if (hosts.isEmpty()) return
        hosts = emptyList()
        prefs.edit().remove(KEY_HOSTS).apply()
    }

    fun setPassword(password: String): Boolean {
        if (password.length < MIN_PASSWORD_LENGTH) return false
        val salt = newPasswordSalt()
        val record = encodePasswordRecord(salt, hashPassword(password, salt))
        prefs.edit().putString(KEY_PASSWORD, record).apply()
        hasPassword = true
        return true
    }

    fun verifyPassword(password: String): Boolean {
        val record = loadPasswordRecord() ?: return false
        return verifyPasswordRecord(record, password)
    }

    private fun loadHosts(): List<String> = decodeBlockedHosts(prefs.getString(KEY_HOSTS, null))

    private fun loadPasswordRecord(): String? =
        prefs.getString(KEY_PASSWORD, null)?.takeIf(String::isNotBlank)

    private fun persistHosts() {
        if (hosts.isEmpty()) {
            prefs.edit().remove(KEY_HOSTS).apply()
        } else {
            prefs.edit().putString(KEY_HOSTS, encodeBlockedHosts(hosts)).apply()
        }
    }

    companion object {
        const val MAX_BLOCKED_HOSTS = 500
        const val MIN_PASSWORD_LENGTH = 4
        private const val KEY_HOSTS = "blocklist_hosts"
        private const val KEY_PASSWORD = "blocklist_password"
    }
}

internal fun normalizeBlockHost(raw: String?): String? {
    val value = raw?.trim()?.lowercase()?.takeIf(String::isNotBlank) ?: return null
    if (value.any(Char::isWhitespace)) return null
    val withScheme = if ("://" in value) value else "https://$value"
    val uri = runCatching { URI(withScheme) }.getOrNull() ?: return null
    if (uri.scheme?.lowercase() !in setOf("http", "https")) return null
    return uri.host
        ?.trim()
        ?.trimEnd('.')
        ?.lowercase()
        ?.takeIf(String::isNotBlank)
}

internal fun isHostBlocked(rawHost: String?, blockedHosts: List<String>): Boolean {
    val host = rawHost?.trim()?.trimEnd('.')?.lowercase()?.takeIf(String::isNotBlank) ?: return false
    return blockedHosts.any { entry -> host == entry || host.endsWith(".$entry") }
}

internal fun encodeBlockedHosts(hosts: List<String>): String =
    hosts
        .mapNotNull(::normalizeBlockHost)
        .distinct()
        .sorted()
        .joinToString(separator = "\n") { encodeBlockField(it.toByteArray(Charsets.UTF_8)) }

internal fun decodeBlockedHosts(raw: String?): List<String> {
    if (raw.isNullOrBlank()) return emptyList()
    return raw.lineSequence()
        .mapNotNull(::decodeBlockField)
        .mapNotNull { String(it, Charsets.UTF_8) }
        .mapNotNull(::normalizeBlockHost)
        .distinct()
        .take(SiteBlocklist.MAX_BLOCKED_HOSTS)
        .sorted()
        .toList()
}

internal fun newPasswordSalt(): ByteArray =
    ByteArray(PASSWORD_SALT_BYTES).also { SecureRandom().nextBytes(it) }

internal fun hashPassword(password: String, salt: ByteArray): ByteArray {
    val spec = PBEKeySpec(password.toCharArray(), salt, PASSWORD_ITERATIONS, PASSWORD_KEY_BITS)
    return try {
        SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
    } finally {
        spec.clearPassword()
    }
}

internal fun encodePasswordRecord(salt: ByteArray, hash: ByteArray): String =
    "${encodeBlockField(salt)}:${encodeBlockField(hash)}"

internal fun verifyPasswordRecord(record: String, password: String): Boolean {
    val parts = record.split(':')
    if (parts.size != 2) return false
    val salt = decodeBlockField(parts[0]) ?: return false
    val expected = decodeBlockField(parts[1]) ?: return false
    return MessageDigest.isEqual(expected, hashPassword(password, salt))
}

private fun encodeBlockField(value: ByteArray): String =
    Base64.getUrlEncoder().withoutPadding().encodeToString(value)

private fun decodeBlockField(value: String): ByteArray? =
    runCatching { Base64.getUrlDecoder().decode(value) }.getOrNull()

private const val PASSWORD_ITERATIONS = 120_000
private const val PASSWORD_KEY_BITS = 256
private const val PASSWORD_SALT_BYTES = 16
