package com.focusx.app.service

import android.app.Service
import android.content.Intent
import android.os.IBinder
import com.focusx.app.FocusXApplication
import com.focusx.app.util.NotificationHelper

class FocusTimerService : Service() {

    companion object {
        const val ACTION_START_FOREGROUND = "com.focusx.app.action.START_FOREGROUND"
        const val ACTION_STOP_FOREGROUND = "com.focusx.app.action.STOP_FOREGROUND"
        const val ACTION_PAUSE = "com.focusx.app.action.PAUSE"
        const val ACTION_RESUME = "com.focusx.app.action.RESUME"
        const val ACTION_RESET = "com.focusx.app.action.RESET"
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val app = applicationContext as FocusXApplication
        val controller = app.timerController

        when (intent?.action) {
            ACTION_START_FOREGROUND -> {
                val state = controller.timerState.value
                val notification = NotificationHelper.buildTimerNotification(
                    this,
                    state.mode,
                    state.status,
                    state.remainingSeconds,
                    controller.getCurrentSubjectName()
                )
                startForeground(NotificationHelper.TIMER_NOTIFICATION_ID, notification)
            }
            ACTION_PAUSE -> controller.pause()
            ACTION_RESUME -> controller.startOrResume()
            ACTION_RESET -> {
                controller.reset()
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
            }
            ACTION_STOP_FOREGROUND -> {
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
            }
        }
        return START_STICKY
    }
}
