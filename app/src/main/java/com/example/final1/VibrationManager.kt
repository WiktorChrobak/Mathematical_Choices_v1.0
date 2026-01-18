package com.example.final1

import android.Manifest
import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.annotation.RequiresPermission

object VibrationManager {

    @RequiresPermission(Manifest.permission.VIBRATE)
    fun tickvibration(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator


            vibrator.vibrate(VibrationEffect.createOneShot(150, 120))        }
    }

    fun govibration(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator


            vibrator.vibrate(VibrationEffect.createOneShot(500, 120))        }
    }

    fun wrongvibration(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator


            vibrator.vibrate(VibrationEffect.createOneShot(300, 200))        }
    }

}