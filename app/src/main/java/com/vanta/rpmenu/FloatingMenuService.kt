package com.vanta.rpmenu

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast

class FloatingMenuService : Service() {
    private lateinit var wm: WindowManager
    private var bubble: View? = null
    private var panel: View? = null
    private var crosshairView: View? = null
    private lateinit var bubbleParams: WindowManager.LayoutParams
    private lateinit var panelParams: WindowManager.LayoutParams

    private val red = Color.rgb(255, 48, 48)
    private val black = Color.rgb(10, 10, 10)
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
            val channel = NotificationChannel("vanta_overlay", "VANTA floating menu",
                NotificationManager.IMPORTANCE_LOW)
            (getSystemService(NOTIFICATION_SERVICE) as NotificationManager).createNotificationChannel(channel)
        }
    }

    private fun buildNotification(): Notification {
        val builder = if (Build.VERSION.SDK_INT >= 26)
            Notification.Builder(this, "vanta_overlay") else Notification.Builder(this)
        return builder.setContentTitle("VANTA floating menu is active")
            .setContentText("Tap the red V button to open or close the panel.")
            .setSmallIcon(android.R.drawable.ic_menu_view)
            .setOngoing(true).build()
    }

    private fun params(width: Int, height: Int, gravity: Int = Gravity.TOP or Gravity.START) =
        WindowManager.LayoutParams(width, height, overlayType,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT).apply {
            this.gravity = gravity
            x = 24
            y = 180
        }

    private fun createBubble() {
        if (bubble != null) return
        val view = TextView(this).apply {
            text = "V"
            textSize = 20f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setBackgroundColor(0xFF9D1717.toInt())
            elevation = 12f
            setOnClickListener { togglePanel() }
        }
        bubbleParams = params(dp(54), dp(54))
        bubble = view
        wm.addView(view, bubbleParams)
        makeDraggable(view, bubbleParams)
    }

    private fun togglePanel() {
        if (panel != null) {
            removePanel()
        } else {
            showPanel()
        }
    }

    private fun showPanel() {
        val compact = Prefs.getCompact(this)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), dp(12), dp(14), dp(12))
            setBackgroundColor(if (Prefs.getNight(this@FloatingMenuService)) 0xFF151515.toInt() else black)
            elevation = 18f
        }
        root.addView(text("VANTA RP MENU", 20, red))
        root.addView(text("Standalone customization • v1.0.0", 11, 0xFFAAAAAA.toInt()))
        root.addView(actionButton("CLOSE MENU") { removePanel() })

        root.addView(text("VISUAL PREFERENCES", 13, red))
        addToggle(root, "Night theme", Prefs.getNight(this)) {
            Prefs.setNight(this, it); refreshPanel()
        }
        addToggle(root, "Crosshair overlay", Prefs.getCrosshair(this)) {
            Prefs.setCrosshair(this, it); updateCrosshair(); refreshPanel()
        }
        addToggle(root, "Compact panel", Prefs.getCompact(this)) {
            Prefs.setCompact(this, it); refreshPanel()
        }

        if (!compact) {
            root.addView(text("DISPLAY LABEL", 13, red))
            val values = listOf("30 FPS", "60 FPS", "90 FPS", "120 FPS")
            val seek = SeekBar(this).apply {
                max = 3
                progress = values.indexOf(Prefs.getFpsLabel(this@FloatingMenuService)).coerceAtLeast(0)
                setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                    override fun onProgressChanged(bar: SeekBar?, value: Int, fromUser: Boolean) {
                        if (fromUser) Prefs.setFpsLabel(this@FloatingMenuService, values[value])
                    }
                    override fun onStartTrackingTouch(bar: SeekBar?) {}
                    override fun onStopTrackingTouch(bar: SeekBar?) {
                        Toast.makeText(this@FloatingMenuService, "Label: ${Prefs.getFpsLabel(this@FloatingMenuService)}", Toast.LENGTH_SHORT).show()
                    }
                })
            }
            root.addView(seek)
            root.addView(text("Current label: ${Prefs.getFpsLabel(this)}", 12, Color.LTGRAY))
            root.addView(actionButton("RESET LOCAL SETTINGS") {
                Prefs.reset(this); refreshPanel()
            })
        }

        panelParams = params(dp(260), WindowManager.LayoutParams.WRAP_CONTENT)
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

    // A passive visual overlay only: it does not send input to or read data from any game.
    private fun updateCrosshair() {
        if (Prefs.getCrosshair(this)) {
            if (crosshairView == null) {
                val mark = TextView(this).apply {
                    text = "+"
                    textSize = 28f
                    setTextColor(0xCCFF4444.toInt())
                    gravity = Gravity.CENTER
                    setShadowLayer(5f, 0f, 0f, Color.BLACK)
                }
                val lp = WindowManager.LayoutParams(
                    dp(42), dp(42), overlayType,
                    WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                        WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                        WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                    PixelFormat.TRANSLUCENT
                ).apply { gravity = Gravity.CENTER }
                crosshairView = mark
                try { wm.addView(mark, lp) } catch (_: Exception) { crosshairView = null }
            }
        } else {
            crosshairView?.let { try { wm.removeView(it) } catch (_: Exception) {} }
            crosshairView = null
        }
    }

    private fun removePanel() {
        panel?.let { try { wm.removeView(it) } catch (_: Exception) {} }
        panel = null
    }

    private fun addToggle(parent: LinearLayout, title: String, checked: Boolean, changed: (Boolean) -> Unit) {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(5), 0, dp(5))
        }
        row.addView(text(title, 14, Color.WHITE), LinearLayout.LayoutParams(0, -2, 1f))
        val toggle = android.widget.Switch(this).apply {
            isChecked = checked
            setOnCheckedChangeListener { _, value -> changed(value) }
        }
        row.addView(toggle)
        parent.addView(row)
    }

    private fun actionButton(title: String, action: () -> Unit) = Button(this).apply {
        text = title
        textSize = 12f
        isAllCaps = false
        setTextColor(Color.WHITE)
        setBackgroundColor(0xFF741919.toInt())
        setOnClickListener { action() }
    }

    private fun text(value: String, size: Int, color: Int) = TextView(this).apply {
        text = value
        textSize = size.toFloat()
        setTextColor(color)
        setPadding(0, dp(5), 0, dp(5))
    }

    private fun makeDraggable(view: View, lp: WindowManager.LayoutParams) {
        var startX = 0
        var startY = 0
        var touchX = 0f
        var touchY = 0f
        view.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    startX = lp.x; startY = lp.y
                    touchX = event.rawX; touchY = event.rawY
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

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()

    override fun onDestroy() {
        removePanel()
        bubble?.let { try { wm.removeView(it) } catch (_: Exception) {} }
        bubble = null
        crosshairView?.let { try { wm.removeView(it) } catch (_: Exception) {} }
        crosshairView = null
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
