
package com.thinkys.timer

import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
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
    private var overlay: LinearLayout? = null
    private var timer: CountDownTimer? = null
    private var remaining = 20 * 60 * 1000L
    private var running = false

    private lateinit var timeText: TextView
    private lateinit var statusText: TextView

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

        params.gravity = Gravity.TOP or Gravity.END
        params.x = 30
        params.y = 150

        val glass = GradientDrawable().apply {
            setColor(Color.argb(205, 28, 30, 42))
            cornerRadius = 55f
            setStroke(2, Color.argb(100, 255, 255, 255))
        }

        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            background = glass
            setPadding(38, 24, 38, 24)
        }

        val title = TextView(this).apply {
            text = "THINKYS TIMER"
            textSize = 11f
            letterSpacing = 0.18f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
        }

        timeText = TextView(this).apply {
            text = "20:00"
            textSize = 29f
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(0, 5, 0, 5)
        }

        statusText = TextView(this).apply {
            text = "● RUNNING"
            textSize = 10f
            setTextColor(Color.rgb(255, 166, 65))
            gravity = Gravity.CENTER
        }

        val controls = LinearLayout(this).apply {
            gravity = Gravity.CENTER
            orientation = LinearLayout.HORIZONTAL
        }

        val pause = TextView(this).apply {
            text = "  PAUSE  "
            textSize = 12f
            setTextColor(Color.WHITE)
            setPadding(8, 12, 8, 4)
            setOnClickListener {
                if (running) {
                    timer?.cancel()
                    running = false
                    statusText.text = "● PAUSED"
                    text = "  RESUME  "
                } else {
                    startTimer()
                    text = "  PAUSE  "
                }
            }
        }

        val stop = TextView(this).apply {
            text = "  STOP  "
            textSize = 12f
            setTextColor(Color.rgb(255, 130, 110))
            setPadding(8, 12, 8, 4)
            setOnClickListener {
                timer?.cancel()
                remaining = 20 * 60 * 1000L
                running = false
                updateTime()
                statusText.text = "● STOPPED"
                pause.text = "  RESUME  "
            }
        }

        controls.addView(pause)
        controls.addView(stop)

        container.addView(title)
        container.addView(timeText)
        container.addView(statusText)
        container.addView(controls)

        overlay = container

        container.setOnTouchListener { view, event ->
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
                    params.x = (p[2] - (event.rawX - p[0])).toInt()
                    params.y = (p[3] + (event.rawY - p[1])).toInt()
                    wm.updateViewLayout(view, params)
                    true
                }

                else -> false
            }
        }

        wm.addView(container, params)
        startTimer()
    }

    private fun startTimer() {
        running = true
        statusText.text = "● RUNNING"

        timer?.cancel()

        timer = object : CountDownTimer(remaining, 1000) {
            override fun onTick(millis: Long) {
                remaining = millis
                updateTime()
            }

            override fun onFinish() {
                remaining = 0
                running = false
                updateTime()
                statusText.text = "● COMPLETE"
            }
        }.start()
    }

    private fun updateTime() {
        val minutes = remaining / 60000
        val seconds = (remaining % 60000) / 1000
        timeText.text = String.format("%02d:%02d", minutes, seconds)
    }

    override fun onDestroy() {
        timer?.cancel()
        overlay?.let {
            if (it.isAttachedToWindow) wm.removeView(it)
        }
        overlay = null
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
