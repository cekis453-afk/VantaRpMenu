package com.vanta.rpmenu

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private val red = 0xFFFF3939.toInt()
    private val bg = 0xFF090909.toInt()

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

    private fun showHome() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 32, 24, 24)
            setBackgroundColor(bg)
        }
        root.addView(label("VANTA RP MENU", 28, red))
        root.addView(label("Standalone floating customization panel", 14, 0xFFBBBBBB.toInt()))
        root.addView(label("This app is independent from One State RP. It does not change game data or gameplay.", 14, 0xFF999999.toInt()))
        root.addView(button("ENABLE FLOATING MENU") { enableOverlay() })
        root.addView(button("OPEN LOCAL SETTINGS") { showSettings() })
        root.addView(button("STOP FLOATING MENU") {
            stopService(Intent(this, FloatingMenuService::class.java))
            Toast.makeText(this, "Floating menu stopped", Toast.LENGTH_SHORT).show()
        })
        root.addView(label("Permission is used only to display the draggable panel over other apps.", 12, 0xFF777777.toInt()))
        setContentView(root)
    }

    private fun showSettings() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 32, 24, 24)
            setBackgroundColor(bg)
        }
        root.addView(label("LOCAL SETTINGS", 26, red))
        root.addView(label("These preferences are stored on this device only.", 14, 0xFFAAAAAA.toInt()))
        root.addView(button("Night theme: ${Prefs.getNight(this)}") {
            Prefs.setNight(this, !Prefs.getNight(this)); showSettings()
        })
        root.addView(button("Crosshair overlay: ${Prefs.getCrosshair(this)}") {
            Prefs.setCrosshair(this, !Prefs.getCrosshair(this)); showSettings()
        })
        root.addView(button("Compact panel: ${Prefs.getCompact(this)}") {
            Prefs.setCompact(this, !Prefs.getCompact(this)); showSettings()
        })
        root.addView(button("Display label: ${Prefs.getFpsLabel(this)}") {
            val values = listOf("30 FPS", "60 FPS", "90 FPS", "120 FPS")
            val next = values[(values.indexOf(Prefs.getFpsLabel(this)) + 1) % values.size]
            Prefs.setFpsLabel(this, next); showSettings()
        })
        root.addView(button("RESET ALL SETTINGS") { Prefs.reset(this); showSettings() })
        root.addView(button("BACK") { showHome() })
        setContentView(root)
    }

    private fun enableOverlay() {
        if (!Settings.canDrawOverlays(this)) {
            val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:$packageName"))
            startActivity(intent)
            Toast.makeText(this, "Allow 'Display over other apps', then tap Enable again.", Toast.LENGTH_LONG).show()
            return
        }
        val intent = Intent(this, FloatingMenuService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) startForegroundService(intent)
        else startService(intent)
        Toast.makeText(this, "VANTA floating menu enabled", Toast.LENGTH_SHORT).show()
    }

    private fun label(text: String, size: Int, color: Int) = TextView(this).apply {
        this.text = text
        textSize = size.toFloat()
        setTextColor(color)
        setPadding(0, 12, 0, 12)
    }

    private fun button(text: String, action: () -> Unit) = Button(this).apply {
        this.text = text
        setTextColor(0xFFFFFFFF.toInt())
        setBackgroundColor(0xFF6F1515.toInt())
        isAllCaps = false
        setOnClickListener { action() }
        val params = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
        params.setMargins(0, 10, 0, 10)
        layoutParams = params
    }
}
