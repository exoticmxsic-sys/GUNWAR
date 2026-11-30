package com.example.audio

import android.content.Context
import android.os.Build
import android.os.CombinedVibration
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

object HapticManager {

    var isVibrationEnabled: Boolean = true

    fun vibrateShot(context: Context) {
        if (!isVibrationEnabled) return
        vibrate(context, milliseconds = 25, amplitude = 180)
    }

    fun vibrateHit(context: Context) {
        if (!isVibrationEnabled) return
        vibrate(context, milliseconds = 65, amplitude = 255)
    }

    fun vibrateExplosion(context: Context) {
        if (!isVibrationEnabled) return
        vibrate(context, milliseconds = 110, amplitude = 230)
    }

    fun vibrateDash(context: Context) {
        if (!isVibrationEnabled) return
        vibrate(context, milliseconds = 18, amplitude = 120)
    }

    private fun vibrate(context: Context, milliseconds: Long, amplitude: Int) {
        runCatching {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vibratorManager?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }

            if (vibrator?.hasVibrator() == true) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    val effect = VibrationEffect.createOneShot(milliseconds, amplitude.coerceIn(1, 255))
                    vibrator.vibrate(effect)
                } else {
                    @Suppress("DEPRECATION")
                    vibrator.vibrate(milliseconds)
                }
            }
        }
    }
}
