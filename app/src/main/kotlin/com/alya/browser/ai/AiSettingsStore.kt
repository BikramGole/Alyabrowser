package com.alya.browser.ai

import android.content.SharedPreferences
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import java.security.KeyStore
import java.util.Base64
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

class AiSettingsStore(
    private val prefs: SharedPreferences,
) {
    fun load(): AiConfig {
        val encrypted = prefs.getString(KEY_API_KEY_ENCRYPTED, null)
        val legacy = prefs.getString(KEY_API_KEY_LEGACY, null)
        val apiKey = when {
            !encrypted.isNullOrBlank() -> decrypt(encrypted).orEmpty()
            !legacy.isNullOrBlank() -> {
                runCatching { encrypt(legacy) }.getOrNull()?.let { token ->
                    prefs.edit()
                        .putString(KEY_API_KEY_ENCRYPTED, token)
                        .remove(KEY_API_KEY_LEGACY)
                        .apply()
                }
                legacy
            }
            else -> ""
        }
        return AiConfig(
            apiKey = apiKey,
            model = prefs.getString(KEY_MODEL, AiConfig.DEFAULT_MODEL) ?: AiConfig.DEFAULT_MODEL,
        )
    }

    fun save(config: AiConfig) {
        val editor = prefs.edit()
            .putString(KEY_MODEL, config.model.ifBlank { AiConfig.DEFAULT_MODEL })
            .remove(KEY_API_KEY_LEGACY)
        if (config.apiKey.isBlank()) {
            editor.remove(KEY_API_KEY_ENCRYPTED)
        } else {
            editor.putString(KEY_API_KEY_ENCRYPTED, encrypt(config.apiKey))
        }
        editor.apply()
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

    private fun decrypt(token: String): String? {
        val parts = token.split('.', limit = 2)
        if (parts.size != 2) return null
        return runCatching {
            val iv = Base64.getUrlDecoder().decode(parts[0])
            val ciphertext = Base64.getUrlDecoder().decode(parts[1])
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.DECRYPT_MODE, secretKey(), GCMParameterSpec(128, iv))
            String(cipher.doFinal(ciphertext), Charsets.UTF_8)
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

    private companion object {
        private const val KEY_API_KEY_ENCRYPTED = "openrouter_api_key_encrypted"
        private const val KEY_API_KEY_LEGACY = "openrouter_api_key"
        private const val KEY_MODEL = "openrouter_model"
        private const val KEY_ALIAS = "alya_ai_settings_v1"
        private const val ANDROID_KEYSTORE = "AndroidKeyStore"
        private const val TRANSFORMATION = "AES/GCM/NoPadding"
    }
}
