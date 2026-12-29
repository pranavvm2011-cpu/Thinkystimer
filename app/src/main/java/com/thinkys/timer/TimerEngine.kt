
package com.thinkys.timer

import android.os.CountDownTimer

class TimerEngine(
    private val onTick: (Long) -> Unit,
    private val onFinish: () -> Unit
) {
    private var timer: CountDownTimer? = null

    fun start(duration: Long) {
        timer?.cancel()

        timer = object : CountDownTimer(duration, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                onTick(millisUntilFinished)
            }

            override fun onFinish() {
                onFinish()
            }
        }.start()
    }

    fun stop() {
        timer?.cancel()
        timer = null
    }
}
