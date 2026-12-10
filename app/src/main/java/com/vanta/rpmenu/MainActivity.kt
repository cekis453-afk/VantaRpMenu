package com.vanta.rpmenu

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private val bg = Color.rgb(9, 8, 17)
    private val purple = Color.rgb(166, 92, 255)
    private val muted = Color.rgb(175, 165, 195)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        showHome()

        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 41)
        }
    }

    private fun base(): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(25), dp(20), dp(24))
            setBackgroundColor(bg)
        }
    }

    private fun showHome() {
        val root = base()
        root.addView(label("V A N T A   X", 30, purple, true))
        root.addView(label("VERSION 2.0  •  ANDROID PANEL", 11, muted))
        root.addView(space(20))
        root.addView(cardTitle("CONTROL CENTER"))
        root.addView(label("Bağımsız görsel özelleştirme paneli", 14, Color.WHITE))
        root.addView(label("Oyun verilerine müdahale etmez. Ayarlar cihazında saklanır.", 12, muted))
        root.addView(space(16))
        root.addView(actionButton("✦  FLOATING PANELİ BAŞLAT") { enableOverlay() })
        root.addView(actionButton("⚙  GÖRÜNÜM VE AYARLAR") { showSettings() })
        root.addView(actionButton("■  FLOATING PANELİ DURDUR") {
            stopService(Intent(this, FloatingMenuService::class.java))
            Toast.makeText(this, "Panel durduruldu", Toast.LENGTH_SHORT).show()
        })
        root.addView(space(24))
        root.addView(cardTitle("VANTA X"))
        root.addView(label("Mor neon arayüz • Sürüklenebilir panel • Yerel ayarlar", 12, muted))
        root.addView(label("Görsel araçlar yalnızca ekran üstü kişiselleştirme içindir.", 11, muted))
        setContentView(ScrollView(this).apply { addView(root) })
    }

    private fun showSettings() {
        val root = base()
        root.addView(label("SETTINGS", 27, purple, true))
        root.addView(label("LOCAL DEVICE PREFERENCES", 11, muted))
        root.addView(space(16))

        root.addView(actionButton("GECE TEMASI: ${if (Prefs.getNight(this)) "AÇIK" else "KAPALI"}") {
            Prefs.setNight(this, !Prefs.getNight(this)); showSettings()
        })
        root.addView(actionButton("NİŞANGÂH: ${if (Prefs.getCrosshair(this)) "AÇIK" else "KAPALI"}") {
            Prefs.setCrosshair(this, !Prefs.getCrosshair(this)); showSettings()
        })
        root.addView(actionButton("KOMPAKT PANEL: ${if (Prefs.getCompact(this)) "AÇIK" else "KAPALI"}") {
            Prefs.setCompact(this, !Prefs.getCompact(this)); showSettings()
        })
        root.addView(actionButton("FPS ETİKETİ: ${Prefs.getFpsLabel(this)}") {
            val values = listOf("30 FPS", "60 FPS", "90 FPS", "120 FPS")
            val next = values[(values.indexOf(Prefs.getFpsLabel(this)) + 1) % values.size]
            Prefs.setFpsLabel(this, next); showSettings()
        })
        root.addView(actionButton("ŞEFFAFLIK: %${Prefs.getOpacity(this)}") {
            val next = if (Prefs.getOpacity(this) >= 100) 60 else Prefs.getOpacity(this) + 10
            Prefs.setOpacity(this, next); showSettings()
        })
        root.addView(actionButton("AYARLARI SIFIRLA") {
            Prefs.reset(this); showSettings()
        })
        root.addView(space(12))
        root.addView(actionButton("←  ANA SAYFAYA DÖN") { showHome() })
        setContentView(ScrollView(this).apply { addView(root) })
    }

    private fun enableOverlay() {
        if (!Settings.canDrawOverlays(this)) {
            val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName"))
            startActivity(intent)
            Toast.makeText(this, "Diğer uygulamaların üzerinde gösterme iznini aç, sonra tekrar dene.", Toast.LENGTH_LONG).show()
            return
        }
        val intent = Intent(this, FloatingMenuService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) startForegroundService(intent)
        else startService(intent)
        Toast.makeText(this, "VANTA X paneli başlatıldı", Toast.LENGTH_SHORT).show()
    }

    private fun label(value: String, size: Int, color: Int, bold: Boolean = false) =
        TextView(this).apply {
            text = value
            textSize = size.toFloat()
            setTextColor(color)
            if (bold) setTypeface(null, android.graphics.Typeface.BOLD)
            setPadding(0, dp(7), 0, dp(7))
        }

    private fun cardTitle(value: String) = TextView(this).apply {
        text = value
        textSize = 12f
        setTextColor(purple)
        setTypeface(null, android.graphics.Typeface.BOLD)
        setPadding(0, dp(8), 0, dp(8))
    }

    private fun actionButton(value: String, action: () -> Unit) = Button(this).apply {
        text = value
        textSize = 13f
        isAllCaps = false
        setTextColor(Color.WHITE)
        background = GradientDrawable().apply {
            setColor(Color.rgb(30, 20, 45))
            setStroke(dp(1), purple)
            cornerRadius = dp(12).toFloat()
        }
        setPadding(dp(12), dp(8), dp(12), dp(8))
        setOnClickListener { action() }
        val lp = LinearLayout.LayoutParams(-1, -2)
        lp.setMargins(0, dp(7), 0, dp(7))
        layoutParams = lp
    }

    private fun space(height: Int) = android.view.View(this).apply {
        layoutParams = LinearLayout.LayoutParams(1, dp(height))
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
}
