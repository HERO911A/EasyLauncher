package com.hero.easylauncher

import android.animation.ObjectAnimator
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * A cosmetic, iOS-styled lock screen that appears when the device wakes up.
 *
 * IMPORTANT: this does NOT replace Android's actual secure keyguard (PIN /
 * pattern / fingerprint). That security layer is controlled by the OS and
 * still applies underneath - if the user has one set, they'll still see it
 * after swiping this away (or, on some OEMs, this may show on top of it).
 * This activity only recreates the iOS *look* of the lock screen.
 */
class LockScreenActivity : AppCompatActivity() {

    private val handler = Handler(Looper.getMainLooper())
    private lateinit var timeText: TextView
    private lateinit var dateText: TextView
    private lateinit var root: View

    private val clockTicker = object : Runnable {
        override fun run() {
            val now = Date()
            timeText.text = SimpleDateFormat("HH:mm", Locale.getDefault()).format(now)
            dateText.text = SimpleDateFormat("EEEE, d MMMM", Locale.getDefault()).format(now)
            handler.postDelayed(this, 1000)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setShowOnLockScreenCompat()

        window.addFlags(
            WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON or
                WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or
                WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD or
                WindowManager.LayoutParams.FLAG_FULLSCREEN
        )

        setContentView(R.layout.activity_lock_screen)

        root = findViewById(R.id.lockRoot)
        timeText = findViewById(R.id.lockTime)
        dateText = findViewById(R.id.lockDate)

        setupSwipeToUnlock()
    }

    private fun setShowOnLockScreenCompat() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        }
    }

    override fun onResume() {
        super.onResume()
        clockTicker.run()
    }

    override fun onPause() {
        super.onPause()
        handler.removeCallbacks(clockTicker)
    }

    private fun setupSwipeToUnlock() {
        var startY = 0f

        root.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    startY = event.rawY
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    val delta = startY - event.rawY
                    if (delta > 0) root.translationY = -delta.coerceAtMost(600f)
                    true
                }
                MotionEvent.ACTION_UP -> {
                    val delta = startY - event.rawY
                    if (delta > 220) {
                        unlock()
                    } else {
                        ObjectAnimator.ofFloat(root, "translationY", root.translationY, 0f)
                            .setDuration(200).start()
                    }
                    true
                }
                else -> false
            }
        }
    }

    private fun unlock() {
        ObjectAnimator.ofFloat(root, "translationY", root.translationY, -2000f).apply {
            duration = 250
            start()
        }
        handler.postDelayed({ finish() }, 220)
    }

    // Swiping up is the only way out - back button shouldn't dismiss the lock screen
    override fun onBackPressed() { }
}
