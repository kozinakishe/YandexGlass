package com.kozinak.yandexglass

import android.content.ComponentName
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification

class MediaAccessService : NotificationListenerService() {
    private lateinit var manager: MediaSessionManager
    private var activeListener: MediaSessionManager.OnActiveSessionsChangedListener? = null
    private var registeredController: MediaController? = null
    private val controllerCallback = object : MediaController.Callback() {
        override fun onMetadataChanged(metadata: android.media.MediaMetadata?) = refreshWidget()
        override fun onPlaybackStateChanged(state: android.media.session.PlaybackState?) = refreshWidget()
        override fun onSessionDestroyed() = refreshController()
    }

    override fun onListenerConnected() {
        super.onListenerConnected()
        manager = getSystemService(MEDIA_SESSION_SERVICE) as MediaSessionManager
        val component = ComponentName(this, MediaAccessService::class.java)
        activeListener = MediaSessionManager.OnActiveSessionsChangedListener { refreshController(it) }
        try {
            manager.addOnActiveSessionsChangedListener(activeListener!!, component)
        } catch (_: Exception) { }
        refreshController()
    }

    override fun onListenerDisconnected() {
        try { activeListener?.let { manager.removeOnActiveSessionsChangedListener(it) } } catch (_: Exception) { }
        registeredController?.unregisterCallback(controllerCallback)
        registeredController = null
        MusicWidget.controller = null
        refreshWidget()
        super.onListenerDisconnected()
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) = refreshController()
    override fun onNotificationRemoved(sbn: StatusBarNotification?) = refreshController()

    private fun refreshController() {
        try {
            val sessions = manager.getActiveSessions(ComponentName(this, MediaAccessService::class.java))
            refreshController(sessions)
        } catch (_: Exception) { refreshWidget() }
    }

    private fun refreshController(sessions: List<MediaController>?) {
        val chosen = sessions?.firstOrNull { it.packageName == "ru.yandex.music" }
            ?: sessions?.firstOrNull { it.packageName.contains("yandex", true) }
            ?: sessions?.firstOrNull()
        if (registeredController !== chosen) {
            registeredController?.unregisterCallback(controllerCallback)
            registeredController = chosen
            chosen?.registerCallback(controllerCallback)
        }
        MusicWidget.controller = chosen
        refreshWidget()
    }

    private fun refreshWidget() = MusicWidget.updateAll(this, MusicWidget.controller)
}
