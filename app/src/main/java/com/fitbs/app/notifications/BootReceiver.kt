package com.fitbs.app.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.fitbs.app.data.local.db.FitBSDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        if (action != Intent.ACTION_BOOT_COMPLETED && action != Intent.ACTION_MY_PACKAGE_REPLACED) return
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val db = FitBSDatabase.getInstance(context)
                val enabled = db.reminderDao().getEnabled()
                ReminderScheduler.scheduleAll(context, enabled)
            } finally {
                pending.finish()
            }
        }
    }
}
