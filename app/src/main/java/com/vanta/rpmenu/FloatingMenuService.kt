package com.vanta.rpmenu

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast

class FloatingMenuService : Service() {
    private lateinit var wm: WindowManager
    private var bubble: View? = null
    private var panel: View? = null
    private var crosshairView: View? = null
    private lateinit var bubbleParams: WindowManager.LayoutParams
    private lateinit var panelParams: WindowManager.LayoutParams

    private val purple = Color.rgb(174, 105, 255)
    private val bg = Color.rgb(13, 10, 22)
    private val card = Color.rgb(30, 22, 43)
    private val overlayType get() = if (Build.VERSION.SDK_INT >= 26)
        WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        else WindowManager.LayoutParams.TYPE_PHONE

    override fun onCreate() {
        super.onCreate()
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        createNotificationChannel()
        startForeground(1001, buildNotification())
        createBubble()
        updateCrosshair()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int = START_STICKY

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= 26) {
            val channel = NotificationChannel(
                "vanta_overlay", "VANTA X floating menu",
                NotificationManager.IMPORTANCE_LOW
            )
            (getSystemService(NOTIFICATION_SERVICE) as NotificationManager)
                .createNotificationChannel(channel)
        }
    }

    private fun buildNotification(): Notification {
        val builder = if (Build.VERSION.SDK_INT >= 26)
            Notification.Builder(this, "vanta_overlay")
        else Notification.Builder(this)

        return builder.setContentTitle("VANTA X is active")
            .setContentText("Tap the V button to open or close the panel.")
            .setSmallIcon(android.R.drawable.ic_menu_view)
            .setOngoing(true)
            .build()
    }

    private fun params(width: Int, height: Int, gravity: Int = Gravity.TOP or Gravity.START) =
        WindowManager.LayoutParams(
            width, height, overlayType,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            this.gravity = gravity
            x = dp(20)
            y = dp(180)
        }

    private fun rounded(color: Int, stroke: Int = purple) =
        GradientDrawable().apply {
            setColor(color)
            setStroke(dp(1), stroke)
            cornerRadius = dp(13).toFloat()
        }

    private fun createBubble() {
        if (bubble != null) return

        val view = TextView(this).apply {
            text = "V"
            textSize = 22f
            setTypeface(null, android.graphics.Typeface.BOLD)
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(0xFF9C4DFF.toInt(), 0xFF4A1C78.toInt())
            ).apply {
                shape = GradientDrawable.OVAL
                setStroke(dp(2), 0xFFD6B5FF.toInt())
            }
            elevation = dp(8).toFloat()
            setOnClickListener { togglePanel() }
        }

        bubbleParams = params(dp(56), dp(56))
        bubble = view
        wm.addView(view, bubbleParams)
        makeDraggable(view, bubbleParams)
    }

    private fun togglePanel() {
        if (panel != null) removePanel() else showPanel()
    }

    private fun showPanel() {
        val compact = Prefs.getCompact(this)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), dp(13), dp(14), dp(13))
            background = rounded(bg, 0xFF9950F5.toInt())
            elevation = dp(14).toFloat()
            alpha = Prefs.getOpacity(this@FloatingMenuService) / 100f
        }

        root.addView(text("V A N T A   X", 22, purple, true))
        root.addView(text("CONTROL PANEL  •  v2.0", 10, 0xFFB9A7D0.toInt()))
        root.addView(divider())

        root.addView(section("VISUAL TOOLS"))
        addToggle(root, "Screen crosshair", Prefs.getCrosshair(this)) {
            Prefs.setCrosshair(this, it)
            updateCrosshair()
        }

        root.addView(section("PANEL SETTINGS"))
        addToggle(root, "Night appearance", Prefs.getNight(this)) {
            Prefs.setNight(this, it)
            refreshPanel()
        }
        addToggle(root, "Compact layout", compact) {
            Prefs.setCompact(this, it)
            refreshPanel()
        }

        if (!compact) {
            root.addView(section("DISPLAY LABEL"))
            val values = listOf("30 FPS", "60 FPS", "90 FPS", "120 FPS")
            val seek = SeekBar(this).apply {
                max = 3
                progress = values.indexOf(Prefs.getFpsLabel(this@FloatingMenuService))
                    .coerceAtLeast(0)
                setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                    override fun onProgressChanged(
                        bar: SeekBar?, value: Int, fromUser: Boolean
                    ) {
                        if (fromUser) {
                            Prefs.setFpsLabel(this@FloatingMenuService, values[value])
                        }
                    }
                    override fun onStartTrackingTouch(bar: SeekBar?) {}
                    override fun onStopTrackingTouch(bar: SeekBar?) {
                        Toast.makeText(
                            this@FloatingMenuService,
                            "Label: ${Prefs.getFpsLabel(this@FloatingMenuService)}",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                })
            }
            root.addView(seek)
            root.addView(text("Selected: ${Prefs.getFpsLabel(this)}", 11, Color.LTGRAY))

            root.addView(section("PANEL OPACITY"))
            val opacity = SeekBar(this).apply {
                max = 60
                progress = Prefs.getOpacity(this@FloatingMenuService) - 40
                setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                    override fun onProgressChanged(
                        bar: SeekBar?, value: Int, fromUser: Boolean
                    ) {
                        if (fromUser) {
                            Prefs.setOpacity(this@FloatingMenuService, value + 40)
                            root.alpha = (value + 40) / 100f
                        }
                    }
                    override fun onStartTrackingTouch(bar: SeekBar?) {}
                    override fun onStopTrackingTouch(bar: SeekBar?) {}
                })
            }
            root.addView(opacity)
            root.addView(actionButton("RESET LOCAL SETTINGS") {
                Prefs.reset(this)
                refreshPanel()
            })
        }

        root.addView(actionButton("CLOSE PANEL") { removePanel() })

        val width = if (compact) dp(230) else dp(285)
        panelParams = params(width, WindowManager.LayoutParams.WRAP_CONTENT)
        panelParams.x = dp(16)
        panelParams.y = dp(245)
        panel = root
        wm.addView(root, panelParams)
        makeDraggable(root, panelParams)
    }

    private fun refreshPanel() {
        removePanel()
        showPanel()
        updateCrosshair()
    }

    private fun updateCrosshair() {
        if (Prefs.getCrosshair(this)) {
            if (crosshairView == null) {
                val mark = TextView(this).apply {
                    text = "+"
                    textSize = 30f
                    setTextColor(0xFFD6B5FF.toInt())
                    gravity = Gravity.CENTER
                    setShadowLayer(6f, 0f, 0f, Color.BLACK)
                }
                val lp = WindowManager.LayoutParams(
                    dp(42), dp(42), overlayType,
                    WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                        WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                        WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                    PixelFormat.TRANSLUCENT
                ).apply { gravity = Gravity.CENTER }

                crosshairView = mark
                try {
                    wm.addView(mark, lp)
                } catch (_: Exception) {
                    crosshairView = null
                }
            }
        } else {
            crosshairView?.let {
                try { wm.removeView(it) } catch (_: Exception) {}
            }
            crosshairView = null
        }
    }

    private fun addToggle(
        parent: LinearLayout,
        title: String,
        checked: Boolean,
        changed: (Boolean) -> Unit
    ) {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(5), 0, dp(5))
        }

        row.addView(
            text(title, 13, Color.WHITE),
            LinearLayout.LayoutParams(0, -2, 1f)
        )

        val toggle = Switch(this).apply {
            isChecked = checked
            setOnCheckedChangeListener { _, value -> changed(value) }
        }
        row.addView(toggle)
        parent.addView(row)
    }

    private fun actionButton(title: String, action: () -> Unit) =
        Button(this).apply {
            text = title
            textSize = 11f
            isAllCaps = false
            setTextColor(Color.WHITE)
            background = rounded(card)
            setOnClickListener { action() }
            val lp = LinearLayout.LayoutParams(-1, -2)
            lp.setMargins(0, dp(5), 0, dp(5))
            layoutParams = lp
        }

    private fun section(value: String) =
        TextView(this).apply {
            text = value
            textSize = 10f
            setTypeface(null, android.graphics.Typeface.BOLD)
            setTextColor(purple)
            setPadding(0, dp(10), 0, dp(4))
        }

    private fun divider() = View(this).apply {
        setBackgroundColor(0xFF65418A.toInt())
        layoutParams = LinearLayout.LayoutParams(-1, dp(1))
    }

    private fun text(
        value: String,
        size: Int,
        color: Int,
        bold: Boolean = false
    ) = TextView(this).apply {
        text = value
        textSize = size.toFloat()
        setTextColor(color)
        if (bold) setTypeface(null, android.graphics.Typeface.BOLD)
        setPadding(0, dp(4), 0, dp(4))
    }

    private fun makeDraggable(view: View, lp: WindowManager.LayoutParams) {
        var startX = 0
        var startY = 0
        var touchX = 0f
        var touchY = 0f

        view.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    startX = lp.x
                    startY = lp.y
                    touchX = event.rawX
                    touchY = event.rawY
                    false
                }
                MotionEvent.ACTION_MOVE -> {
                    lp.x = startX + (event.rawX - touchX).toInt()
                    lp.y = startY + (event.rawY - touchY).toInt()
                    try { wm.updateViewLayout(view, lp) } catch (_: Exception) {}
                    true
                }
                else -> false
            }
        }
    }

    private fun removePanel() {
        panel?.let {
            try { wm.removeView(it) } catch (_: Exception) {}
        }
        panel = null
    }

    private fun dp(value: Int) =
        (value * resources.displayMetrics.density).toInt()

    override fun onDestroy() {
        removePanel()
        bubble?.let {
            try { wm.removeView(it) } catch (_: Exception) {}
        }
        bubble = null
        crosshairView?.let {
            try { wm.removeView(it) } catch (_: Exception) {}
        }
        crosshairView = null
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
