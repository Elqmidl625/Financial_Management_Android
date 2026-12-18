package com.hust.financialmanagement.work

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters

class DailyReminderWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        ReminderNotificationHelper.showDailyReminder(applicationContext)
        return Result.success()
    }
}
