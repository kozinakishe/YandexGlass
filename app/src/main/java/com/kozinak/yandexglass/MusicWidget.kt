package com.kozinak.yandexglass

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.LinearGradient
import android.graphics.RadialGradient
import android.graphics.Shader
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.PlaybackState
import android.widget.RemoteViews

class MusicWidget : AppWidgetProvider() {
    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        val c = controller
        when (intent.action) {
            ACTION_PREV -> c?.transportControls?.skipToPrevious()
            ACTION_PLAY -> {
                if (c?.playbackState?.state == PlaybackState.STATE_PLAYING) c.transportControls.pause()
                else c?.transportControls?.play()
            }
            ACTION_NEXT -> c?.transportControls?.skipToNext()
        }
        updateAll(context, c)
    }

    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        ids.forEach { update(context, manager, it, controller) }
    }

    companion object {
        const val ACTION_PREV = "com.kozinak.yandexglass.PREV"
        const val ACTION_PLAY = "com.kozinak.yandexglass.PLAY"
        const val ACTION_NEXT = "com.kozinak.yandexglass.NEXT"
        @Volatile var controller: MediaController? = null

        fun updateAll(context: Context, c: MediaController?) {
            val manager = AppWidgetManager.getInstance(context)
            manager.getAppWidgetIds(ComponentName(context, MusicWidget::class.java))
                .forEach { update(context, manager, it, c) }
        }

        private fun update(context: Context, manager: AppWidgetManager, id: Int, c: MediaController?) {
            val views = RemoteViews(context.packageName, R.layout.widget_music)
            val metadata = c?.metadata
            val title = metadata?.getString(MediaMetadata.METADATA_KEY_TITLE)
            val artist = metadata?.getString(MediaMetadata.METADATA_KEY_ARTIST)
            views.setTextViewText(R.id.title, title?.takeIf { it.isNotBlank() } ?: "Сейчас ничего не играет")
            views.setTextViewText(R.id.artist, artist?.takeIf { it.isNotBlank() } ?: "Открой Яндекс Музыку")

            val art: Bitmap? = metadata?.getBitmap(MediaMetadata.METADATA_KEY_DISPLAY_ICON)
                ?: metadata?.getBitmap(MediaMetadata.METADATA_KEY_ART)
                ?: metadata?.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART)
            if (art != null) views.setImageViewBitmap(R.id.cover, art)
            else views.setImageViewResource(R.id.cover, R.drawable.art_placeholder)
            views.setImageViewBitmap(R.id.aurora, createAurora(art))

            val playing = c?.playbackState?.state == PlaybackState.STATE_PLAYING
            views.setImageViewResource(R.id.play, if (playing) R.drawable.ic_pause else R.drawable.ic_play)
            views.setContentDescription(R.id.play, if (playing) "Пауза" else "Воспроизвести")
            views.setOnClickPendingIntent(R.id.previous, action(context, ACTION_PREV, id * 10 + 1))
            views.setOnClickPendingIntent(R.id.play, action(context, ACTION_PLAY, id * 10 + 2))
            views.setOnClickPendingIntent(R.id.next, action(context, ACTION_NEXT, id * 10 + 3))

            val launch = context.packageManager.getLaunchIntentForPackage("ru.yandex.music")
                ?: Intent(context, MainActivity::class.java)
            views.setOnClickPendingIntent(R.id.widgetRoot, PendingIntent.getActivity(
                context, id, launch, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            ))
            manager.updateAppWidget(id, views)
        }

        private fun createAurora(art: Bitmap?): Bitmap {
            val width = 420
            val height = 420
            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            val colors = if (art != null && !art.isRecycled) {
                try {
                    val points = arrayOf(
                        art.getPixel(art.width / 2, art.height / 2),
                        art.getPixel(art.width / 4, art.height / 3),
                        art.getPixel(art.width * 3 / 4, art.height * 2 / 3)
                    )
                    points.map { color ->
                        val r = (Color.red(color) * 0.72f + 48).toInt().coerceIn(0, 255)
                        val g = (Color.green(color) * 0.72f + 48).toInt().coerceIn(0, 255)
                        val b = (Color.blue(color) * 0.72f + 58).toInt().coerceIn(0, 255)
                        Color.rgb(r, g, b)
                    }
                } catch (_: Exception) { listOf(Color.rgb(107, 75, 190), Color.rgb(36, 151, 180), Color.rgb(190, 77, 155)) }
            } else listOf(Color.rgb(107, 75, 190), Color.rgb(36, 151, 180), Color.rgb(190, 77, 155))

            val base = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(0f, 0f, width.toFloat(), height.toFloat(),
                    intArrayOf(Color.rgb(15, 19, 38), Color.rgb(20, 25, 48), Color.rgb(11, 17, 34)), null, Shader.TileMode.CLAMP)
            }
            canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), base)
            val glowPoints = arrayOf(70f to 70f, 355f to 100f, 245f to 370f)
            colors.forEachIndexed { index, color ->
                val (x, y) = glowPoints[index]
                val glow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = RadialGradient(x, y, 245f, intArrayOf((color and 0x00FFFFFF) or (0x88000000.toInt()), (color and 0x00FFFFFF) or (0x00000000)), null, Shader.TileMode.CLAMP)
                }
                canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), glow)
            }
            val sheen = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(0f, 0f, width.toFloat(), height.toFloat(),
                    intArrayOf(0x22FFFFFF, 0x00FFFFFF, 0x12FFFFFF), null, Shader.TileMode.CLAMP)
            }
            canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), sheen)
            return bitmap
        }

        private fun action(context: Context, action: String, request: Int): PendingIntent =
            PendingIntent.getBroadcast(
                context, request, Intent(context, MusicWidget::class.java).setAction(action),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
    }
}
