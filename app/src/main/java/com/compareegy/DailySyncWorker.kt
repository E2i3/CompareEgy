package com.compareegy

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters

class DailySyncWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        OfferRepository.refreshDailyPricesAndAvailability()
        return Result.success()
    }
}
