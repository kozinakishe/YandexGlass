package com.kozinak.yandexglass

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(13, 16, 31)
        window.navigationBarColor = Color.rgb(13, 16, 31)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(24), dp(28), dp(24), dp(28))
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(Color.rgb(13, 16, 31), Color.rgb(31, 24, 59), Color.rgb(13, 35, 52))
            )
        }
        fun text(value: String, size: Float, color: Int, bold: Boolean = false) = TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            if (bold) setTypeface(typeface, Typeface.BOLD)
        }
        root.addView(text("Yandex Glass", 30f, Color.WHITE, true))
        root.addView(text("MUSIC WIDGET  ·  2 × 2", 11f, Color.rgb(159, 215, 246), true).apply {
            letterSpacing = .12f
            setPadding(0, dp(5), 0, dp(18))
        })
        root.addView(text(
            "Полупрозрачный стеклянный плеер для главного экрана. Показывает обложку, трек и исполнителя, управляет воспроизведением Яндекс Музыки.",
            16f, Color.rgb(220, 225, 241)
        ))
        val access = Button(this).apply {
            text = "①  Разрешить доступ к уведомлениям"
            isAllCaps = false
            setOnClickListener { startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)) }
        }
        root.addView(access, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(54)).apply {
            topMargin = dp(26)
        })
        val openMusic = Button(this).apply {
            text = "②  Открыть Яндекс Музыку"
            isAllCaps = false
            setOnClickListener {
                val launch = packageManager.getLaunchIntentForPackage("ru.yandex.music")
                if (launch != null) startActivity(launch)
                else startActivity(Intent(Intent.ACTION_VIEW, android.net.Uri.parse("https://music.yandex.ru/")))
            }
        }
        root.addView(openMusic, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(54)).apply {
            topMargin = dp(10)
        })
        root.addView(text(
            "③  Вернись на главный экран, зажми пустое место → Виджеты → Yandex Glass. Добавь виджет и выбери сетку 2×2, если лаунчер предложит размер. Запусти трек.",
            14f, Color.rgb(185, 195, 220)
        ).apply { setPadding(0, dp(24), 0, 0) })
        root.addView(text(
            "Если музыка уже играет, а виджет пустой, проверь разрешение уведомлений и перезапусти Яндекс Музыку.",
            12f, Color.rgb(147, 162, 194)
        ).apply { setPadding(0, dp(18), 0, 0) })
        setContentView(root)
    }
}
