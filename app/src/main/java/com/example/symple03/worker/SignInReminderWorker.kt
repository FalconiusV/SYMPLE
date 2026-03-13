package com.example.symple03.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.symple03.R
import com.example.symple03.data.local.dao.MenstrualDayDao
import com.example.symple03.utils.NotificationHelper
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@HiltWorker
class SignInReminderWorker @AssistedInject constructor(
    @Assisted private val context: Context,
    @Assisted workerParams: WorkerParameters,
    private val dayDao: MenstrualDayDao
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        return try {
            val today = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))
            val todayDay = dayDao.getByDate(today)

            if (todayDay == null) {
                // User hasn't signed in today
                val lastDay = dayDao.getLastSignedDay()
                if (lastDay != null) {
                    // Only remind if user has been active before
                    NotificationHelper.showNotification(
                        context = context,
                        notificationId = 1001,
                        title = context.getString(R.string.notification_sign_in_title),
                        message = context.getString(R.string.notification_sign_in_body)
                    )
                }
            }

            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }
}
