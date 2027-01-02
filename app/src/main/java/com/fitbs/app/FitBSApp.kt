package com.fitbs.app

import android.app.Application
import com.fitbs.app.data.repository.AppContainer
import com.fitbs.app.data.seed.FitBSDatabaseSeeder
import com.fitbs.app.notifications.NotificationHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class FitBSApp : Application() {
    lateinit var container: AppContainer
        private set

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        NotificationHelper.createChannels(this)
        appScope.launch {
            FitBSDatabaseSeeder.seedIfNeeded(container, this@FitBSApp)
        }
    }
}
