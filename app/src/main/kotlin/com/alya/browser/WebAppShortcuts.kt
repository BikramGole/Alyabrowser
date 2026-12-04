package com.alya.browser

import android.content.Context
import android.content.Intent
import android.content.pm.ShortcutInfo
import android.content.pm.ShortcutManager
import android.graphics.drawable.Icon
import com.alya.browser.browser.WebAppEntry

object WebAppShortcuts {
    const val ACTION_OPEN_WEBAPP = "com.alya.browser.action.OPEN_WEBAPP"
    const val EXTRA_WEBAPP_URL = "com.alya.browser.extra.WEBAPP_URL"

    fun pin(context: Context, entry: WebAppEntry): Boolean {
        val manager = context.getSystemService(ShortcutManager::class.java) ?: return false
        if (!manager.isRequestPinShortcutSupported) return false
        val shortcut = shortcut(context, entry)
        return runCatching {
            manager.requestPinShortcut(shortcut, null)
        }.getOrDefault(false)
    }

    fun remove(context: Context, entry: WebAppEntry) {
        val manager = context.getSystemService(ShortcutManager::class.java) ?: return
        runCatching {
            manager.disableShortcuts(listOf(shortcutId(entry)), "Removed from Alya")
        }
    }

    private fun shortcut(context: Context, entry: WebAppEntry): ShortcutInfo =
        ShortcutInfo.Builder(context, shortcutId(entry))
            .setShortLabel(entry.name.take(40))
            .setLongLabel(entry.name)
            .setIcon(Icon.createWithResource(context, R.mipmap.ic_launcher))
            .setIntent(
                Intent(context, MainActivity::class.java).apply {
                    action = ACTION_OPEN_WEBAPP
                    putExtra(EXTRA_WEBAPP_URL, entry.startUrl)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                },
            )
            .build()

    private fun shortcutId(entry: WebAppEntry): String = "alya-webapp-${entry.id}"
}
