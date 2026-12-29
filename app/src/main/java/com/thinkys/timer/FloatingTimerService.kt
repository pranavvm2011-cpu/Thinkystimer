
package com.thinkys.timer

import android.app.Service
import android.content.Intent
import android.graphics.PixelFormat
import android.os.IBinder
import android.os.CountDownTimer
import android.view.Gravity
import android.view.MotionEvent
import android.view.WindowManager
import android.widget.TextView

class FloatingTimerService : Service() {

    private lateinit var windowManager: WindowManager
    private var overlay: TextView? = null
    private var timer: CountDownTimer? = null

    override fun onCreate() {
        super.onCreate()

        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager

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

        overlay = TextView(this).apply {
            text = "20:00"
            textSize = 25f
            setTextColor(0xFFFFFFFF.toInt())
            setBackgroundColor(0xCC252535.toInt())
            gravity = Gravity.CENTER
            setPadding(35, 20, 35, 20)

            var initialX = 0f
            var initialY = 0f
            var startX = 0
            var startY = 0

            setOnTouchListener { view, event ->
                when (event.action) {
                    MotionEvent.ACTION_DOWN -> {
                        initialX = event.rawX
                        initialY = event.rawY
                        startX = params.x
                        startY = params.y
                        true
                    }
                    MotionEvent.ACTION_MOVE -> {
                        params.x = startX - (event.rawX - initialX).toInt()
                        params.y = startY + (event.rawY - initialY).toInt()
                        windowManager.updateViewLayout(view, params)
                        true
                    }
                    else -> true
                }
            }
        }

        windowManager.addView(overlay, params)

        timer = object : CountDownTimer(20 * 60 * 1000L, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                val minutes = millisUntilFinished / 60000
                val seconds = (millisUntilFinished % 60000) / 1000

                overlay?.text = String.format("%02d:%02d", minutes, seconds)
            }

            override fun onFinish() {
                overlay?.text = "00:00"
            }
        }.start()
    }

    override fun onDestroy() {
        timer?.cancel()
        overlay?.let { windowManager.removeView(it) }
        overlay = null
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
