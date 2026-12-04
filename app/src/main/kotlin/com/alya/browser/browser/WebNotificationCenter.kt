package com.alya.browser.browser

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.drawable.Icon
import android.os.Build
import android.os.Handler
import android.os.Looper
import com.alya.browser.MainActivity
import com.alya.browser.R
import org.mozilla.geckoview.WebNotification
import org.mozilla.geckoview.WebNotificationDelegate
import java.net.URI

class WebNotificationCenter(private val context: Context) : WebNotificationDelegate {
    private val notificationManager =
        context.getSystemService(NotificationManager::class.java)
    private val mainHandler = Handler(Looper.getMainLooper())
    private val active = mutableMapOf<String, WebNotification>()
    private val ids = mutableMapOf<String, Int>()
    private var nextId = NOTIFICATION_ID_BASE

    init {
        createChannel()
    }

    override fun onShowNotification(notification: WebNotification) {
        mainHandler.post { showNotification(notification) }
    }

    override fun onCloseNotification(notification: WebNotification) {
        mainHandler.post { closeNotification(notification) }
    }

    fun handleClick(key: String?, action: String?) {
        mainHandler.post {
            val notification = key?.let(active::remove) ?: return@post
            if (action.isNullOrBlank()) {
                notification.click()
            } else {
                notification.click(action)
            }
        }
    }

    fun clearActive() {
        mainHandler.post {
            active.keys.toList().forEach { key ->
                ids.remove(key)?.let(notificationManager::cancel)
            }
            active.clear()
        }
    }

    private fun showNotification(notification: WebNotification) {
        if (!canPostNotifications()) return
        val key = key(notification)
        val id = ids[key] ?: nextId++.also { ids[key] = it }
        active[key] = notification
        notificationManager.notify(id, buildNotification(notification, key, id))
        notification.show()
    }

    private fun closeNotification(notification: WebNotification) {
        val key = key(notification)
        ids.remove(key)?.let(notificationManager::cancel)
        active.remove(key)
    }

    private fun buildNotification(
        webNotification: WebNotification,
        key: String,
        id: Int,
    ): Notification {
        val host = runCatching { URI(webNotification.origin).host }.getOrNull()
        val builder = Notification.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_brand_abyssal)
            .setContentTitle(webNotification.title?.takeIf(String::isNotBlank) ?: host ?: "Alya")
            .setContentText(webNotification.text.orEmpty())
            .setSubText(host)
            .setAutoCancel(!webNotification.requireInteraction)
            .setShowWhen(true)
            .setCategory(Notification.CATEGORY_MESSAGE)
            .setContentIntent(contentIntent(webNotification, key, id, null))
        if (webNotification.privateBrowsing) {
            builder.setVisibility(Notification.VISIBILITY_PRIVATE)
        }
        webNotification.actions?.take(MAX_ACTIONS).orEmpty().forEach { action ->
            builder.addAction(
                Notification.Action.Builder(
                    Icon.createWithResource(context, R.drawable.ic_brand_abyssal),
                    action.title,
                    contentIntent(webNotification, key, id, action.name),
                ).build(),
            )
        }
        return builder.build()
    }

    private fun contentIntent(
        webNotification: WebNotification,
        key: String,
        id: Int,
        action: String?,
    ): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            this.action = ACTION_OPEN_NOTIFICATION
            putExtra(EXTRA_NOTIFICATION_KEY, key)
            putExtra(EXTRA_NOTIFICATION_URL, webNotification.source ?: webNotification.origin)
            putExtra(EXTRA_NOTIFICATION_ACTION, action)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }
        return PendingIntent.getActivity(
            context,
            id * 10 + (action?.hashCode()?.and(7) ?: 0),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    private fun createChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Website notifications",
            NotificationManager.IMPORTANCE_DEFAULT,
        ).apply {
            description = "Notifications sent by websites you allow"
        }
        notificationManager.createNotificationChannel(channel)
    }

    private fun canPostNotifications(): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED

    private fun key(notification: WebNotification): String =
        "${notification.origin}|${notification.tag.orEmpty()}|${notification.title.orEmpty()}"

    companion object {
        const val ACTION_OPEN_NOTIFICATION = "com.alya.browser.action.OPEN_NOTIFICATION"
        const val EXTRA_NOTIFICATION_KEY = "com.alya.browser.extra.NOTIFICATION_KEY"
        const val EXTRA_NOTIFICATION_URL = "com.alya.browser.extra.NOTIFICATION_URL"
        const val EXTRA_NOTIFICATION_ACTION = "com.alya.browser.extra.NOTIFICATION_ACTION"
        private const val CHANNEL_ID = "alya_web_notifications"
        private const val NOTIFICATION_ID_BASE = 4100
        private const val MAX_ACTIONS = 3
    }
}
