package com.example.fypcompanion.reminders

import android.content.Context
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.example.fypcompanion.util.ReminderRules
import java.util.concurrent.TimeUnit

/** Schedules and cancels milestone reminders using WorkManager (survives app and device restarts). */
object ReminderScheduler {

    private fun workName(milestoneId: Int) = "milestone_reminder_$milestoneId"

    fun schedule(context: Context, milestoneId: Int, dueDate: Long) {
        val delay = ReminderRules.reminderDelayMs(dueDate, System.currentTimeMillis()) ?: return
        val request = OneTimeWorkRequestBuilder<ReminderWorker>()
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .setInputData(workDataOf(ReminderWorker.KEY_MILESTONE_ID to milestoneId))
            .build()
        WorkManager.getInstance(context)
            .enqueueUniqueWork(workName(milestoneId), ExistingWorkPolicy.REPLACE, request)
    }

    fun cancel(context: Context, milestoneId: Int) {
        WorkManager.getInstance(context).cancelUniqueWork(workName(milestoneId))
    }
}
