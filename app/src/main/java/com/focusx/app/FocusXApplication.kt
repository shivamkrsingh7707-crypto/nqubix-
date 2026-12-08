package com.focusx.app

import android.app.Application
import android.content.Intent
import android.os.Process
import com.focusx.app.data.local.FocusXDatabase
import com.focusx.app.data.preferences.UserPreferencesRepository
import com.focusx.app.data.repository.FocusXRepository
import com.focusx.app.service.TimerController
import com.focusx.app.util.NotificationHelper
import kotlin.system.exitProcess

class FocusXApplication : Application() {
    lateinit var database: FocusXDatabase
        private set

    lateinit var repository: FocusXRepository
        private set

    lateinit var timerController: TimerController
        private set

    override fun onCreate() {
        super.onCreate()
        Thread.setDefaultUncaughtExceptionHandler { _, throwable ->
            runCatching {
                val intent = Intent(this, CrashActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    putExtra("crash_trace", throwable.stackTraceToString())
                }
                startActivity(intent)
                Thread.sleep(400)
            }
            Process.killProcess(Process.myPid())
            exitProcess(10)
        }

        NotificationHelper.createChannels(this)
        database = FocusXDatabase.getInstance(this)
        val prefsRepo = UserPreferencesRepository(this)
        repository = FocusXRepository(database, prefsRepo)
        timerController = TimerController(this, repository)
    }
}
