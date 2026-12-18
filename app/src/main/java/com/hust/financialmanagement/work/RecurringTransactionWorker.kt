package com.hust.financialmanagement.work

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.hust.financialmanagement.FinancialManagementApplication

class RecurringTransactionWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val app = applicationContext as? FinancialManagementApplication ?: return Result.failure()
        return runCatching {
            app.container.recurringRepository.processDueRecurringTransactions()
            Result.success()
        }.getOrElse {
            Result.retry()
        }
    }
}
