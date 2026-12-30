package com.thinkys.timer

import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.CountDownTimer
import android.os.IBinder
import android.view.Gravity
import android.view.MotionEvent
import android.view.WindowManager
import android.view.animation.OvershootInterpolator
import android.widget.LinearLayout
import android.widget.TextView

class FloatingTimerService : Service() {

    private lateinit var wm: WindowManager
    private var panel: LinearLayout? = null
    private var timer: CountDownTimer? = null

    private var remaining = 20 * 60 * 1000L
    private var running = false

    private lateinit var clock: TextView
    private lateinit var status: TextView
    private lateinit var pause: TextView

    override fun onCreate() {
        super.onCreate()

        wm = getSystemService(WINDOW_SERVICE) as WindowManager

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        )

        params.gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
        params.y = 180

        val glass = GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            intArrayOf(
                Color.argb(190, 150, 160, 200),
                Color.argb(150, 30, 32, 55),
                Color.argb(170, 60, 70, 120)
            )
        ).apply {
            cornerRadius = 60f
            setStroke(3, Color.argb(170, 255, 255, 255))
        }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            background = glass
            setPadding(32, 18, 32, 18)
        }

        val handle = TextView(this).apply {
            text = "THINKYS TIMER  ⋮"
            textSize = 11f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            setPadding(15, 10, 15, 15)
        }

        clock = TextView(this).apply {
            text = "20:00"
            textSize = 34f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            s
