
package com.thinkys.timer

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = Color.BLACK
        window.navigationBarColor = Color.BLACK

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(Color.rgb(12, 12, 18))
            setPadding(32, 32, 32, 32)
        }

        val title = TextView(this).apply {
            text = "thinky's timer"
            textSize = 30f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }

        val timer = TextView(this).apply {
            text = "20:00"
            textSize = 64f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(0, 50, 0, 50)
        }

        val start = TextView(this).apply {
            text = "START FOCUS"
            textSize = 18f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setBackgroundColor(Color.rgb(75, 75, 110))
            setPadding(45, 25, 45, 25)
        }

        layout.addView(title)
        layout.addView(timer)
        layout.addView(start)

        setContentView(layout)
    }
}
