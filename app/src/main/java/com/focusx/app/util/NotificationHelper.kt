package com.focusx.app.util

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.focusx.app.MainActivity
import com.focusx.app.R
import com.focusx.app.data.model.TimerMode
import com.focusx.app.data.model.TimerStatus
import com.focusx.app.service.FocusTimerService

object NotificationHelper {
    const val CHANNEL_TIMER = "focus_timer_channel"
    const val CHANNEL_COMPLETE = "session_complete_channel"
    const val CHANNEL_REMINDERS = "study_reminders_channel"

    const val TIMER_NOTIFICATION_ID = 1001
    const val COMPLETE_NOTIFICATION_ID = 1002

    fun createChannels(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val timerChannel = NotificationChannel(
            CHANNEL_TIMER,
            context.getString(R.string.channel_timer_name),
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = context.getString(R.string.channel_timer_desc)
            setShowBadge(false)
        }

        val completeChannel = NotificationChannel(
            CHANNEL_COMPLETE,
            context.getString(R.string.channel_complete_name),
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = context.getString(R.string.channel_complete_desc)
            enableVibration(true)
        }

        val remindersChannel = NotificationChannel(
            CHANNEL_REMINDERS,
            context.getString(R.string.channel_reminders_name),
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = context.getString(R.string.channel_reminders_desc)
            enableVibration(true)
        }

        manager.createNotificationChannels(listOf(timerChannel, completeChannel, remindersChannel))
    }

    fun buildTimerNotification(
        context: Context,
        mode: TimerMode,
        status: TimerStatus,
        remainingSeconds: Int,
        subjectName: String?
    ): Notification {
        val contentIntent = PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val toggleActionIntent = Intent(context, FocusTimerService::class.java).apply {
            action = if (status == TimerStatus.RUNNING) {
                FocusTimerService.ACTION_PAUSE
            } else {
                FocusTimerService.ACTION_RESUME
            }
        }
        val togglePending = PendingIntent.getService(
            context,
            1,
            toggleActionIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val stopIntent = Intent(context, FocusTimerService::class.java).apply {
            action = FocusTimerService.ACTION_RESET
        }
        val stopPending = PendingIntent.getService(
            context,
            2,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val title = buildString {
            append(mode.label)
            if (!subjectName.isNullOrBlank() && mode == TimerMode.FOCUS) {
                append(" • ")
                append(subjectName)
            }
        }
        val timeText = DateTimeUtils.formatCountdown(remainingSeconds)
        val statusLabel = if (status == TimerStatus.PAUSED) " (Paused)" else ""

        return NotificationCompat.Builder(context, CHANNEL_TIMER)
            .setSmallIcon(R.drawable.ic_timer_notification)
            .setContentTitle(title)
            .setContentText("$timeText remaining$statusLabel")
            .setContentIntent(contentIntent)
            .setOngoing(status == TimerStatus.RUNNING)
            .setOnlyAlertOnce(true)
            .addAction(
                0,
                if (status == TimerStatus.RUNNING) "Pause" else "Resume",
                togglePending
            )
            .addAction(0, "Reset", stopPending)
            .build()
    }

    fun showSessionCompleteNotification(
        context: Context,
        completedMode: TimerMode,
        subjectName: String?
    ) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val contentIntent = PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val title = when (completedMode) {
            TimerMode.FOCUS -> "Focus Session Complete!"
            TimerMode.SHORT_BREAK -> "Short Break Complete"
            TimerMode.LONG_BREAK -> "Long Break Complete"
        }
        val body = when (completedMode) {
            TimerMode.FOCUS -> {
                val subj = subjectName ?: "your study session"
                "Great work on $subj. Time for a well-earned break."
            }
            TimerMode.SHORT_BREAK, TimerMode.LONG_BREAK -> "Recharged and ready? Start your next focus block."
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_COMPLETE)
            .setSmallIcon(R.drawable.ic_timer_notification)
            .setContentTitle(title)
            .setContentText(body)
            .setContentIntent(contentIntent)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()

        manager.notify(COMPLETE_NOTIFICATION_ID, notification)
    }

    fun showReminderNotification(context: Context, reminderId: Long, title: String) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val contentIntent = PendingIntent.getActivity(
            context,
            reminderId.toInt(),
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_REMINDERS)
            .setSmallIcon(R.drawable.ic_timer_notification)
            .setContentTitle("FocusX Study Reminder")
            .setContentText(title)
            .setContentIntent(contentIntent)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()

        manager.notify(2000 + reminderId.toInt(), notification)
    }
}
