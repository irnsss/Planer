package com.discipline.planner

import android.app.Application
import com.discipline.planner.notification.ReminderScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class DisciplinePlannerApp : Application() {
    override fun onCreate() {
        super.onCreate()
        CoroutineScope(Dispatchers.IO).launch {
            ReminderScheduler.scheduleAll(this@DisciplinePlannerApp)
        }
    }
}
