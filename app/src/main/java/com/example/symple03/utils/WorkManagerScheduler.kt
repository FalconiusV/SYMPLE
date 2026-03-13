package com.example.symple03.utils

import android.content.Context
import androidx.work.*
import com.example.symple03.worker.AbnormalDurationWorker
import com.example.symple03.worker.CycleReminderWorker
import com.example.symple03.worker.SignInReminderWorker
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WorkManagerScheduler @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        const val SIGN_IN_REMINDER_TAG = "sign_in_reminder"
        const val CYCLE_REMINDER_TAG = "cycle_reminder"
        const val ABNORMAL_DURATION_TAG = "abnormal_duration"
    }

    fun scheduleAll() {
        scheduleSignInReminder()
        scheduleCycleReminder()
        scheduleAbnormalDurationCheck()
    }

    private fun scheduleSignInReminder() {
        val constraints = Constraints.Builder()
            .setRequiresBatteryNotLow(false)
            .build()

        val request = PeriodicWorkRequestBuilder<SignInReminderWorker>(
            1, TimeUnit.DAYS
        )
            .setConstraints(constraints)
            .addTag(SIGN_IN_REMINDER_TAG)
            .setInitialDelay(1, TimeUnit.HOURS)
            .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            SIGN_IN_REMINDER_TAG,
            ExistingPeriodicWorkPolicy.UPDATE,
            request
        )
    }

    private fun scheduleCycleReminder() {
        val request = PeriodicWorkRequestBuilder<CycleReminderWorker>(
            1, TimeUnit.DAYS
        )
            .addTag(CYCLE_REMINDER_TAG)
            .setInitialDelay(2, TimeUnit.HOURS)
            .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            CYCLE_REMINDER_TAG,
            ExistingPeriodicWorkPolicy.UPDATE,
            request
        )
    }

    private fun scheduleAbnormalDurationCheck() {
        val request = PeriodicWorkRequestBuilder<AbnormalDurationWorker>(
            1, TimeUnit.DAYS
        )
            .addTag(ABNORMAL_DURATION_TAG)
            .setInitialDelay(3, TimeUnit.HOURS)
            .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            ABNORMAL_DURATION_TAG,
            ExistingPeriodicWorkPolicy.UPDATE,
            request
        )
    }

    fun cancelAll() {
        WorkManager.getInstance(context).cancelAllWork()
    }
}
