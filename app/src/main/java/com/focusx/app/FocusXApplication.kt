package com.focusx.app

import android.app.Application
import com.focusx.app.data.local.FocusXDatabase
import com.focusx.app.data.preferences.UserPreferencesRepository
import com.focusx.app.data.repository.FocusXRepository
import com.focusx.app.service.TimerController
import com.focusx.app.util.NotificationHelper

class FocusXApplication : Application() {
    lateinit var database: FocusXDatabase
        private set

    lateinit var repository: FocusXRepository
        private set

    lateinit var timerController: TimerController
        private set

    override fun onCreate() {
        super.onCreate()
        NotificationHelper.createChannels(this)
        database = FocusXDatabase.getInstance(this)
        val prefsRepo = UserPreferencesRepository(this)
        repository = FocusXRepository(database, prefsRepo)
        timerController = TimerController(this, repository)
    }
}
