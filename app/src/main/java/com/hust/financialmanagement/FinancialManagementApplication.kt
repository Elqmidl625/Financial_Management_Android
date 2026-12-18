package com.hust.financialmanagement

import android.app.Application
import com.hust.financialmanagement.di.AppContainer
import com.hust.financialmanagement.di.DefaultAppContainer
import com.hust.financialmanagement.work.FinanceWorkScheduler
import com.hust.financialmanagement.work.ReminderNotificationHelper

class FinancialManagementApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer(this)
        ReminderNotificationHelper.ensureChannel(this)
        FinanceWorkScheduler.scheduleRecurringCheck(this)
    }
}
