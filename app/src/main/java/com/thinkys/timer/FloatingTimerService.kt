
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
    private lateinit var pauseButton: TextView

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
            setColor(Color.argb(220, 30, 32, 45))
            cornerRadius = 45f
            setStroke(2, Color.argb(120, 255, 255, 255))
        }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            background = glass
            setPadding(30, 18, 30, 18)
        }

        // DRAG HANDLE
        val title = TextView(this).apply {
            text = "THINKYS TIMER"
            textSize = 11f
            letterSpacing = 0.15f
            gravity = Gravity.CENTER
            setTextColor(Color.LTGRAY)
            setPadding(10, 8, 10, 12)
        }

        timeText = TextView(this).apply {
            text = "20:00"
            textSize = 29f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            setPadding(0, 5, 0, 5)
        }

        statusText = TextView(this).apply {
            text = "● RUNNING"
            textSize = 10f
            gravity = Gravity.CENTER
            setTextColor(Color.rgb(255, 170, 75))
        }

        val controls = LinearLayout(this).apply {
            gravity = Gravity.CENTER
            orientation = LinearLayout.HORIZONTAL
        }

        pauseButton = TextView(this).apply {
            text = " PAUSE "
            textSize = 13f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            setPadding(12, 15, 12, 12)
            isClickable = true

            setOnClickListener {
                if (running) {
                    timer?.cancel()
                    running = false
                    statusText.text = "● PAUSED"
                    text = " RESUME "
                } else {
                    startTimer()
                }
            }
        }

        val stopButton = TextView(this).apply {
            text = " STOP "
            textSize = 13f
            gravity = Gravity.CENTER
            setTextColor(Color.rgb(255, 125, 110))
            setPadding(12, 15, 12, 12)
            isClickable = true

            setOnClickListener {
                timer?.cancel()
                remaining = 20 * 60 * 1000L
                running = false
                updateTime()
                statusText.text = "● STOPPED"
                pauseButton.text = " RESUME "
            }
        }

        controls.addView(pauseButton)
        controls.addView(stopButton)

        root.addView(title)
        root.addView(timeText)
        root.addView(statusText)
        root.addView(controls)

        // DRAG ONLY USING THE TITLE
        title.setOnTouchListener { view, event ->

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

                    wm.updateViewLayout(root, params)
                    true
                }

                MotionEvent.ACTION_UP -> true

                else -> false
            }
        }

        overlay = root
        wm.addView(root, params)

        startTimer()
    }

    private fun startTimer() {
        running = true
        statusText.text = "● RUNNING"
        pauseButton.text = " PAUSE "

        timer?.cancel()

        timer = object : CountDownTimer(remaining, 1000) {

            override fun onTick(millisUntilFinished: Long) {
                remaining = millisUntilFinished
                updateTime()
            }

            override fun onFinish() {
                remaining = 0
                running = false
                updateTime()
                statusText.text = "● COMPLETE"
                pauseButton.text = " RESUME "
            }
        }.start()
    }

    private fun updateTime() {
        val minutes = remaining / 60000
        val seconds = (remaining % 60000) / 1000

        timeText.text = String.format(
            "%02d:%02d",
            minutes,
            seconds
        )
    }

    override fun onDestroy() {
        timer?.cancel()

        overlay?.let {
            if (it.isAttachedToWindow) {
                wm.removeView(it)
            }
        }

        overlay = null
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
