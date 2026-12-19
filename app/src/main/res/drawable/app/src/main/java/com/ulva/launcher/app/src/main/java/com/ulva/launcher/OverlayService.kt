package com.ulva.launcher

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.MotionEvent
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.TextView

class OverlayService : Service() {

    private lateinit var wm: WindowManager
    private var button: TextView? = null
    private var panel: LinearLayout? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        wm = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        startForeground(1, buildNotification())
        addButton()
    }

    private fun buildNotification(): Notification {
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= 26) {
            nm.createNotificationChannel(
                NotificationChannel("ulva", "ULVA Menü", NotificationManager.IMPORTANCE_LOW)
            )
        }
        return Notification.Builder(this, "ulva")
            .setContentTitle("ULVA Launcher")
            .setContentText("Oyun menüsü aktif")
            .setSmallIcon(R.drawable.ic_launcher)
            .build()
    }

    private fun overlayParams(): WindowManager.LayoutParams =
        WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply { gravity = Gravity.TOP or Gravity.START; x = 24; y = 200 }

    private fun addButton() {
        val params = overlayParams()
        val b = TextView(this).apply {
            text = "ULVA"
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.parseColor("#CC7C4DFF"))
            setPadding(32, 20, 32, 20)
        }
        var startX = 0; var startY = 0; var touchX = 0f; var touchY = 0f; var moved = false
        b.setOnTouchListener { _, e ->
            when (e.action) {
                MotionEvent.ACTION_DOWN -> {
                    startX = params.x; startY = params.y
                    touchX = e.rawX; touchY = e.rawY; moved = false
                }
                MotionEvent.ACTION_MOVE -> {
                    val dx = (e.rawX - touchX).toInt(); val dy = (e.rawY - touchY).toInt()
                    if (Math.abs(dx) > 10 || Math.abs(dy) > 10) moved = true
                    params.x = startX + dx; params.y = startY + dy
                    wm.updateViewLayout(b, params)
                }
                MotionEvent.ACTION_UP -> if (!moved) togglePanel(params)
            }
            true
        }
        wm.addView(b, params)
        button = b
    }

    private fun togglePanel(anchor: WindowManager.LayoutParams) {
        if (panel != null) { wm.removeView(panel); panel = null; return }
        val p = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#EE1B1B2F"))
            setPadding(32, 24, 32, 24)
        }
        fun row(t: String) = TextView(this).apply {
            text = t; setTextColor(Color.WHITE); setPadding(0, 12, 0, 12)
        }
        p.addView(row("ULVA Menü"))
        p.addView(row("FPS ölçer  (yakında)"))
        p.addView(row("Shader aç  (yakında)"))
        p.addView(row("Kapat").apply { setOnClickListener { stopSelf() } })
        val params = overlayParams().apply { x = anchor.x; y = anchor.y + 120 }
        wm.addView(p, params)
        panel = p
    }

    override fun onDestroy() {
        button?.let { wm.removeView(it) }
        panel?.let { wm.removeView(it) }
        super.onDestroy()
    }
}
