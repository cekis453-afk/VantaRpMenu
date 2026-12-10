package com.vanta.rpmenu

import android.content.Context

object Prefs {
    private const val FILE = "vanta_local_settings"
    private fun p(context: Context) = context.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    fun getNight(context: Context) = p(context).getBoolean("night", false)
    fun setNight(context: Context, value: Boolean) = p(context).edit().putBoolean("night", value).apply()

    fun getCrosshair(context: Context) = p(context).getBoolean("crosshair", true)
    fun setCrosshair(context: Context, value: Boolean) = p(context).edit().putBoolean("crosshair", value).apply()

    fun getCompact(context: Context) = p(context).getBoolean("compact", false)
    fun setCompact(context: Context, value: Boolean) = p(context).edit().putBoolean("compact", value).apply()

    fun getFpsLabel(context: Context) = p(context).getString("fps", "60 FPS") ?: "60 FPS"
    fun setFpsLabel(context: Context, value: String) = p(context).edit().putString("fps", value).apply()

    fun reset(context: Context) = p(context).edit()
        .putBoolean("night", false)
        .putBoolean("crosshair", true)
        .putBoolean("compact", false)
        .putString("fps", "60 FPS")
        .apply()
}
