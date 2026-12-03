package com.alya.browser.browser

import android.content.SharedPreferences
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import org.json.JSONObject
import java.net.URI
import java.security.KeyStore
import java.util.Base64
import java.util.UUID
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

data class SavedLogin(
    val id: String,
    val origin: String,
    val username: String,
    val password: String,
    val updatedAt: Long,
) {
    val host: String
        get() = runCatching { URI(origin).host }.getOrNull() ?: origin
}

class PasswordStore(
    private val prefs: SharedPreferences,
) {
    var entries by mutableStateOf(load())
        private set

    fun loginsFor(origin: String): List<SavedLogin> {
        val normalized = normalizeLoginOrigin(origin) ?: return emptyList()
        return entries.filter { it.origin == normalized }
    }

    fun save(origin: String, username: String, password: String): Boolean {
        val normalizedOrigin = normalizeLoginOrigin(origin) ?: return false
        if (password.isEmpty()) return false
        val cleanUsername = username.trim()
        val existing = entries.firstOrNull {
            it.origin == normalizedOrigin && it.username == cleanUsername
        }
        val entry = SavedLogin(
            id = existing?.id ?: UUID.randomUUID().toString(),
            origin = normalizedOrigin,
            username = cleanUsername,
            password = password,
            updatedAt = System.currentTimeMillis(),
        )
        entries = (listOf(entry) + entries.filterNot { it.id == entry.id }).take(MAX_ENTRIES)
        persist()
        return true
    }

    fun remove(id: String) {
        val updated = entries.filterNot { it.id == id }
        if (updated.size == entries.size) return
        entries = updated
        persist()
    }

    fun clear() {
        if (entries.isEmpty()) return
        entries = emptyList()
        prefs.edit().remove(KEY_VAULT).apply()
    }

    private fun persist() {
        if (entries.isEmpty()) {
            prefs.edit().remove(KEY_VAULT).apply()
        } else {
            prefs.edit().putString(KEY_VAULT, encodeVault(entries)).apply()
        }
    }

    private fun load(): List<SavedLogin> {
        val raw = prefs.getString(KEY_VAULT, null) ?: return emptyList()
        return raw.lineSequence()
            .mapNotNull(::decrypt)
            .sortedByDescending { it.updatedAt }
            .take(MAX_ENTRIES)
            .toList()
    }

    private fun encodeVault(entries: List<SavedLogin>): String =
        entries.joinToString(separator = "\n") { entry ->
            val payload = JSONObject()
                .put("id", entry.id)
                .put("origin", entry.origin)
                .put("username", entry.username)
                .put("password", entry.password)
                .put("updatedAt", entry.updatedAt)
                .toString()
            encrypt(payload)
        }

    private fun encrypt(payload: String): String {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, secretKey())
        val iv = Base64.getUrlEncoder().withoutPadding().encodeToString(cipher.iv)
        val ciphertext = Base64.getUrlEncoder()
            .withoutPadding()
            .encodeToString(cipher.doFinal(payload.toByteArray(Charsets.UTF_8)))
        return "$iv.$ciphertext"
    }

    private fun decrypt(token: String): SavedLogin? {
        val parts = token.split('.', limit = 2)
        if (parts.size != 2) return null
        return runCatching {
            val iv = Base64.getUrlDecoder().decode(parts[0])
            val ciphertext = Base64.getUrlDecoder().decode(parts[1])
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.DECRYPT_MODE, secretKey(), GCMParameterSpec(128, iv))
            val json = JSONObject(String(cipher.doFinal(ciphertext), Charsets.UTF_8))
            val origin = normalizeLoginOrigin(json.optString("origin")) ?: return null
            val id = json.optString("id").takeIf(String::isNotBlank) ?: return null
            val password = json.optString("password").takeIf(String::isNotEmpty) ?: return null
            SavedLogin(
                id = id,
                origin = origin,
                username = json.optString("username"),
                password = password,
                updatedAt = json.optLong("updatedAt"),
            )
        }.getOrNull()
    }

    private fun secretKey(): SecretKey {
        val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
        (keyStore.getKey(KEY_ALIAS, null) as? SecretKey)?.let { return it }
        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
        generator.init(
            KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setRandomizedEncryptionRequired(true)
                .build(),
        )
        return generator.generateKey()
    }

    companion object {
        const val MAX_ENTRIES = 200
        private const val KEY_VAULT = "password_vault"
        private const val KEY_ALIAS = "alya_password_vault_v1"
        private const val ANDROID_KEYSTORE = "AndroidKeyStore"
        private const val TRANSFORMATION = "AES/GCM/NoPadding"

        fun normalizeLoginOrigin(raw: String?): String? {
            val value = raw?.trim()?.takeIf(String::isNotBlank) ?: return null
            val withScheme = if ("://" in value) value else "https://$value"
            val uri = runCatching { URI(withScheme) }.getOrNull() ?: return null
            if (!uri.scheme.equals("https", ignoreCase = true)) return null
            if (!uri.userInfo.isNullOrBlank()) return null
            val host = uri.host?.trim()?.trimEnd('.')?.lowercase()?.takeIf(String::isNotBlank) ?: return null
            val port = uri.port.takeIf { it > 0 && it != 443 }
            return if (port == null) "https://$host" else "https://$host:$port"
        }
    }
}
