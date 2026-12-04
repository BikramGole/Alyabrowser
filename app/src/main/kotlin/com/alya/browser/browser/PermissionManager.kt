package com.alya.browser.browser

import android.Manifest
import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.net.URI
import java.util.Base64

enum class PermissionKind(
    val label: String,
    val description: String,
    val androidPermissions: List<String>,
    val askable: Boolean = true,
) {
    CAMERA(
        "Camera",
        "Let sites use the camera for video capture",
        listOf(Manifest.permission.CAMERA),
    ),
    MICROPHONE(
        "Microphone",
        "Let sites record audio",
        listOf(Manifest.permission.RECORD_AUDIO),
    ),
    LOCATION(
        "Location",
        "Let sites request your approximate or precise location",
        listOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION),
    ),
    NOTIFICATIONS(
        "Notifications",
        "Let sites ask to send notifications",
        listOf(Manifest.permission.POST_NOTIFICATIONS),
    ),
    CLIPBOARD(
        "Clipboard",
        "Let sites read clipboard contents",
        emptyList(),
        askable = false,
    ),
    ;

    companion object {
        fun fromAndroidPermission(permission: String): PermissionKind? =
            entries.firstOrNull { permission in it.androidPermissions }
    }
}

enum class PermissionDecision(val label: String) {
    ASK("Ask"),
    ALLOW("Allow"),
    BLOCK("Block"),
    ;

    companion object {
        fun fromId(id: String?): PermissionDecision? = entries.firstOrNull { it.name == id }
    }
}

data class SitePermission(
    val host: String,
    val kind: PermissionKind,
    val decision: PermissionDecision,
    val updatedAt: Long,
)

class PermissionManager(private val prefs: SharedPreferences) {
    var defaults by mutableStateOf(loadDefaults())
        private set

    var sitePermissions by mutableStateOf(loadSitePermissions())
        private set

    fun defaultFor(kind: PermissionKind): PermissionDecision =
        defaults[kind] ?: defaultDecision(kind)

    fun setDefault(kind: PermissionKind, decision: PermissionDecision) {
        val normalized = if (kind.askable) decision else decision.takeUnless { it == PermissionDecision.ASK }
            ?: PermissionDecision.BLOCK
        if (defaults[kind] == normalized) return
        defaults = defaults + (kind to normalized)
        prefs.edit().putString(KEY_DEFAULTS, encodePermissionDefaults(defaults)).apply()
    }

    fun decisionFor(host: String?, kind: PermissionKind): PermissionDecision {
        val normalizedHost = normalizePermissionHost(host) ?: return defaultFor(kind)
        return sitePermissions
            .firstOrNull { it.host == normalizedHost && it.kind == kind }
            ?.decision
            ?: defaultFor(kind)
    }

    fun setSiteDecision(host: String?, kind: PermissionKind, decision: PermissionDecision) {
        val normalizedHost = normalizePermissionHost(host) ?: return
        val entry = SitePermission(
            host = normalizedHost,
            kind = kind,
            decision = decision,
            updatedAt = System.currentTimeMillis(),
        )
        sitePermissions = (
            listOf(entry) + sitePermissions.filterNot {
                it.host == normalizedHost && it.kind == kind
            }
            ).take(MAX_SITE_PERMISSIONS)
        prefs.edit().putString(KEY_SITES, encodeSitePermissions(sitePermissions)).apply()
    }

    fun removeSitePermission(host: String, kind: PermissionKind) {
        val normalizedHost = normalizePermissionHost(host) ?: return
        val updated = sitePermissions.filterNot { it.host == normalizedHost && it.kind == kind }
        if (updated.size == sitePermissions.size) return
        sitePermissions = updated
        persistSites()
    }

    fun clearSitePermissions() {
        if (sitePermissions.isEmpty()) return
        sitePermissions = emptyList()
        prefs.edit().remove(KEY_SITES).apply()
    }

    fun clearSitePermissions(kind: PermissionKind) {
        val updated = sitePermissions.filterNot { it.kind == kind }
        if (updated.size == sitePermissions.size) return
        sitePermissions = updated
        persistSites()
    }

    private fun persistSites() {
        if (sitePermissions.isEmpty()) {
            prefs.edit().remove(KEY_SITES).apply()
        } else {
            prefs.edit().putString(KEY_SITES, encodeSitePermissions(sitePermissions)).apply()
        }
    }

    private fun loadDefaults(): Map<PermissionKind, PermissionDecision> =
        decodePermissionDefaults(prefs.getString(KEY_DEFAULTS, null))

    private fun loadSitePermissions(): List<SitePermission> =
        decodeSitePermissions(prefs.getString(KEY_SITES, null))

    companion object {
        const val MAX_SITE_PERMISSIONS = 300
        private const val KEY_DEFAULTS = "privacy_permission_defaults"
        private const val KEY_SITES = "privacy_site_permissions"

        fun defaultDecision(kind: PermissionKind): PermissionDecision = when (kind) {
            PermissionKind.CLIPBOARD -> PermissionDecision.BLOCK
            else -> PermissionDecision.ASK
        }

        fun normalizePermissionHost(raw: String?): String? {
            val value = raw?.trim()?.lowercase()?.takeIf(String::isNotBlank) ?: return null
            val withScheme = if ("://" in value) value else "https://$value"
            val uri = runCatching { URI(withScheme) }.getOrNull() ?: return null
            return uri.host
                ?.trim()
                ?.trimEnd('.')
                ?.takeIf(String::isNotBlank)
        }
    }
}

internal fun encodePermissionDefaults(defaults: Map<PermissionKind, PermissionDecision>): String =
    defaults.entries
        .sortedBy { it.key.name }
        .joinToString(separator = "\n") { (kind, decision) ->
            "${kind.name}\t${decision.name}"
        }

internal fun decodePermissionDefaults(raw: String?): Map<PermissionKind, PermissionDecision> {
    if (raw.isNullOrBlank()) return emptyMap()
    return raw.lineSequence()
        .mapNotNull { line ->
            val parts = line.split('\t')
            if (parts.size != 2) return@mapNotNull null
            val kind = PermissionKind.entries.firstOrNull { it.name == parts[0] } ?: return@mapNotNull null
            val decision = PermissionDecision.fromId(parts[1]) ?: return@mapNotNull null
            if (!kind.askable && decision == PermissionDecision.ASK) return@mapNotNull null
            kind to decision
        }
        .toMap()
}

internal fun encodeSitePermissions(entries: List<SitePermission>): String =
    entries.joinToString(separator = "\n") { entry ->
        listOf(
            entry.updatedAt.toString(),
            entry.kind.name,
            entry.decision.name,
            encodePermissionField(entry.host),
        ).joinToString(separator = "\t")
    }

internal fun decodeSitePermissions(raw: String?): List<SitePermission> {
    if (raw.isNullOrBlank()) return emptyList()
    return raw.lineSequence()
        .mapNotNull { line ->
            val parts = line.split('\t')
            if (parts.size != 4) return@mapNotNull null
            val updatedAt = parts[0].toLongOrNull() ?: return@mapNotNull null
            val kind = PermissionKind.entries.firstOrNull { it.name == parts[1] } ?: return@mapNotNull null
            val decision = PermissionDecision.fromId(parts[2]) ?: return@mapNotNull null
            if (!kind.askable && decision == PermissionDecision.ASK) return@mapNotNull null
            val host = decodePermissionField(parts[3]) ?: return@mapNotNull null
            if (host.isBlank()) return@mapNotNull null
            SitePermission(host, kind, decision, updatedAt)
        }
        .take(PermissionManager.MAX_SITE_PERMISSIONS)
        .toList()
}

private fun encodePermissionField(value: String): String =
    Base64.getUrlEncoder()
        .withoutPadding()
        .encodeToString(value.toByteArray(Charsets.UTF_8))

private fun decodePermissionField(value: String): String? =
    runCatching {
        String(Base64.getUrlDecoder().decode(value), Charsets.UTF_8)
    }.getOrNull()
