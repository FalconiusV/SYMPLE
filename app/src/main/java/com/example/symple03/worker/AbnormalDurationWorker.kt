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
class AbnormalDurationWorker @AssistedInject constructor(
    @Assisted private val context: Context,
    @Assisted workerParams: WorkerParameters,
    private val repository: MenstrualRepository
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        return try {
            val consecutiveDays = repository.getConsecutiveSignInDays()

            when {
                consecutiveDays > 18 -> {
                    NotificationHelper.showNotification(
                        context = context,
                        notificationId = 1005,
                        title = context.getString(R.string.notification_abnormal_title),
                        message = context.getString(R.string.notification_abnormal_very_long)
                    )
                }
                consecutiveDays in 15..18 -> {
                    NotificationHelper.showNotification(
                        context = context,
                        notificationId = 1004,
                        title = context.getString(R.string.notification_abnormal_title),
                        message = context.getString(R.string.notification_abnormal_long, consecutiveDays)
                    )
                }
            }

            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }
}
