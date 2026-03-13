package com.example.symple03.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.symple03.R
import com.example.symple03.data.repository.MenstrualRepository
import com.example.symple03.utils.NotificationHelper
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

@HiltWorker
class CycleReminderWorker @AssistedInject constructor(
    @Assisted private val context: Context,
    @Assisted workerParams: WorkerParameters,
    private val repository: MenstrualRepository
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        return try {
            val daysSince = repository.getDaysSinceLastPeriod()

            when {
                daysSince in 28..30 -> {
                    NotificationHelper.showNotification(
                        context = context,
                        notificationId = 1002,
                        title = context.getString(R.string.notification_cycle_title),
                        message = context.getString(R.string.notification_cycle_approaching)
                    )
                }
                daysSince > 30 -> {
                    NotificationHelper.showNotification(
                        context = context,
                        notificationId = 1003,
                        title = context.getString(R.string.notification_cycle_title),
                        message = context.getString(R.string.notification_cycle_late)
                    )
                }
            }

            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }
}
