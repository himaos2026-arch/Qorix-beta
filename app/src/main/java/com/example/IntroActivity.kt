package com.example

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.widget.FrameLayout
import android.widget.TextView
import android.widget.VideoView

/** Shows the QORIX intro once. Tap anywhere to skip. */
class IntroActivity : Activity() {
    private var opened = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (getSharedPreferences("intro", MODE_PRIVATE).getBoolean("seen", false)) {
            openApp()
            return
        }
        val video = VideoView(this)
        val root = FrameLayout(this)
        root.setBackgroundColor(Color.WHITE)
        root.addView(video, FrameLayout.LayoutParams(-1, -1, Gravity.CENTER))
        val mark = TextView(this)
        mark.text = "DEMO by Athokpam Labs\nPreview, not a real launch"
        mark.gravity = Gravity.CENTER
        mark.textSize = 26f
        mark.setTextColor(Color.argb(60, 0, 0, 0))
        mark.rotation = -30f
        root.addView(mark, FrameLayout.LayoutParams(-2, -2, Gravity.CENTER))
        root.setOnClickListener { openApp() }
        setContentView(root)
        video.setOnCompletionListener { openApp() }
        video.setOnErrorListener { _, _, _ -> openApp(); true }
        video.setVideoURI(Uri.parse("android.resource://$packageName/${R.raw.qorix_intro}"))
        video.start()
    }

    private fun openApp() {
        if (opened) return
        opened = true
        getSharedPreferences("intro", MODE_PRIVATE).edit().putBoolean("seen", true).apply()
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}
