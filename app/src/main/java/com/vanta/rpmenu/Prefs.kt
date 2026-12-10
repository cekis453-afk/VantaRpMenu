package com.vanta.rpmenu

import android.content.Context

object Prefs {
    private const val FILE = "vanta_local_settings"
    private fun p(context: Context) =
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    fun getNight(context: Context) = p(context).getBoolean("night", true)
    fun setNight(context: Context, value: Boolean) =
        p(context).edit().putBoolean("night", value).apply()

    fun getCrosshair(context: Context) = p(context).getBoolean("crosshair", true)
    fun setCrosshair(context: Context, value: Boolean) =
        p(context).edit().putBoolean("crosshair", value).apply()

    fun getCompact(context: Context) = p(context).getBoolean("compact", false)
    fun setCompact(context: Context, value: Boolean) =
        p(context).edit().putBoolean("compact", value).apply()

    fun getFpsLabel(context: Context) =
        p(context).getString("fps", "60 FPS") ?: "60 FPS"
    fun setFpsLabel(context: Context, value: String) =
        p(context).edit().putString("fps", value).apply()

    fun getOpacity(context: Context) = p(context).getInt("opacity", 95)
    fun setOpacity(context: Context, value: Int) =
        p(context).edit().putInt("opacity", value.coerceIn(40, 100)).apply()

    fun getAccent(context: Context) = p(context).getString("accent", "purple") ?: "purple"
    fun setAccent(context: Context, value: String) =
        p(context).edit().putString("accent", value).apply()

    fun reset(context: Context) {
        p(context).edit()
            .putBoolean("night", true)
            .putBoolean("crosshair", true)
            .putBoolean("compact", false)
            .putString("fps", "60 FPS")
            .putInt("opacity", 95)
            .putString("accent", "purple")
            .apply()
    }
}
