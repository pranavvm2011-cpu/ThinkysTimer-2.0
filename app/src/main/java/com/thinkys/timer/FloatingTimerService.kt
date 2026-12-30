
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

        val background = GradientDrawable().apply {
            setColor(Color.argb(225, 25, 27, 40))
            cornerRadius = 42f
            setStroke(2, Color.argb(110, 255, 255, 255))
        }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            background = background
            setPadding(32, 18, 32, 18)
            elevation = 18f
        }

        val handle = TextView(this).apply {
            text = "THINKYS TIMER  ⋮"
            textSize = 11f
            gravity = Gravity.CENTER
            setTextColor(Color.LTGRAY)
            setPadding(15, 10, 15, 15)
        }

        clock = TextView(this).apply {
            text = "20:00"
            textSize = 34f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            setPadding(10, 8, 10, 8)
        }

        status = TextView(this).apply {
            text = "● RUNNING"
            textSize = 10f
            gravity = Gravity.CENTER
            setTextColor(Color.rgb(255, 165, 70))
        }

        val buttons = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }

        pause = TextView(this).apply {
            text = " PAUSE "
            textSize = 13f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            setPadding(15, 18, 15, 12)

            setOnClickListener {
                if (running) {
                    timer?.cancel()
                    running = false
                    status.text = "● PAUSED"
                    text = " RESUME "
                } else {
                    startCountdown()
                }
            }
        }

        val reset = TextView(this).apply {
            text = " RESET "
            textSize = 13f
            gravity = Gravity.CENTER
            setTextColor(Color.rgb(255, 160, 100))
            setPadding(15, 18, 15, 12)

            setOnClickListener {
                timer?.cancel()
                remaining = 20 * 60 * 1000L
                running = false
                updateClock()
                status.text = "● STOPPED"
                pause.text = " RESUME "
            }
        }

        buttons.addView(pause)
        buttons.addView(reset)

        root.addView(handle)
        root.addView(clock)
        root.addView(status)
        root.addView(buttons)

        handle.setOnTouchListener { view, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    view.tag = floatArrayOf(
                        event.rawX,
                        event.rawY,
                        params.x.toFloat(),
                        params.y.toFloat()
                    )
                    true
                }

                MotionEvent.ACTION_MOVE -> {
                    val p = view.tag as FloatArray
                    params.x = (p[2] + event.rawX - p[0]).toInt()
                    params.y = (p[3] + event.rawY - p[1]).toInt()
                    wm.updateViewLayout(root, params)
                    true
                }

                MotionEvent.ACTION_UP -> true
                else -> false
            }
        }

        panel = root
        wm.addView(root, params)

        startCountdown()
    }

    private fun startCountdown() {
        running = true
        status.text = "● RUNNING"
        pause.text = " PAUSE "

        timer?.cancel()

        timer = object : CountDownTimer(remaining, 1000) {
            override fun onTick(millis: Long) {
                remaining = millis
                updateClock()
            }

            override fun onFinish() {
                remaining = 0
                running = false
                updateClock()
                status.text = "● COMPLETE"
                pause.text = " RESUME "
            }
        }.start()
    }

    private fun updateClock() {
        val minutes = remaining / 60000
        val seconds = (remaining % 60000) / 1000
        clock.text = String.format("%02d:%02d", minutes, seconds)
    }

    override fun onDestroy() {
        timer?.cancel()

        panel?.let {
            if (it.isAttachedToWindow) {
                wm.removeView(it)
            }
        }

        panel = null
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
