package com.example.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R

interface FeedbackPerformer {
    fun onCountTick(vibrationEnabled: Boolean)
    fun onTargetCompleted(
        duroodTitle: String,
        targetCount: Int,
        vibrationEnabled: Boolean,
        notificationEnabled: Boolean
    )
}

class TasbeehFeedbackHelper(private val context: Context) : FeedbackPerformer {

    init {
        createNotificationChannel()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.notification_channel_name),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = context.getString(R.string.notification_channel_desc)
                enableVibration(true)
            }
            val manager = context.getSystemService(NotificationManager::class.java)
            manager?.createNotificationChannel(channel)
        }
    }

    override fun onCountTick(vibrationEnabled: Boolean) {
        if (!vibrationEnabled) return
        val vibrator = resolveVibrator() ?: return
        if (!vibrator.hasVibrator()) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createOneShot(24L, 120))
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(24L)
        }
    }

    override fun onTargetCompleted(
        duroodTitle: String,
        targetCount: Int,
        vibrationEnabled: Boolean,
        notificationEnabled: Boolean
    ) {
        if (vibrationEnabled) {
            vibrateCelebration()
        }
        if (notificationEnabled) {
            postCompletionNotification(duroodTitle, targetCount)
        }
    }

    private fun vibrateCelebration() {
        val vibrator = resolveVibrator() ?: return
        if (!vibrator.hasVibrator()) return
        val timings = longArrayOf(0L, 140L, 90L, 140L, 90L, 260L)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val amplitudes = intArrayOf(0, 200, 0, 220, 0, 255)
            vibrator.vibrate(VibrationEffect.createWaveform(timings, amplitudes, -1))
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(timings, -1)
        }
    }

    private fun postCompletionNotification(duroodTitle: String, targetCount: Int) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_star)
            .setContentTitle(context.getString(R.string.notification_complete_title))
            .setContentText("$duroodTitle • $targetCount / $targetCount")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        runCatching {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
        }
    }

    private fun resolveVibrator(): Vibrator? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = context.getSystemService(VibratorManager::class.java)
            vm?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }

    companion object {
        const val CHANNEL_ID = "tasbeeh_completion_channel"
        const val NOTIFICATION_ID = 1001
    }
}
