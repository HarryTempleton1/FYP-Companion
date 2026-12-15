package com.example.fypcompanion.reminders

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.fypcompanion.MainActivity
import com.example.fypcompanion.data.AppDatabase
import com.example.fypcompanion.data.Milestone
import com.example.fypcompanion.ui.common.formatDate

/** Runs in the background at the scheduled time and shows the milestone reminder notification. */
class ReminderWorker(appContext: Context, params: WorkerParameters) :
    CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val milestoneId = inputData.getInt(KEY_MILESTONE_ID, -1)
        if (milestoneId < 0) return Result.failure()

        // Read the milestone again, in case it was completed or deleted since scheduling
        val milestone = AppDatabase.getInstance(applicationContext).milestoneDao().getById(milestoneId)
        if (milestone == null || milestone.isComplete) return Result.success()

        showNotification(milestone)
        return Result.success()
    }

    @SuppressLint("MissingPermission") // permission is checked below
    private fun showNotification(milestone: Milestone) {
        val context = applicationContext

        val permissionMissing = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        if (permissionMissing || !NotificationManagerCompat.from(context).areNotificationsEnabled()) return

        val channel = NotificationChannel(
            CHANNEL_ID,
            "Milestone reminders",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply { description = "Reminders for upcoming project milestones" }
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)

        val openApp = PendingIntent.getActivity(
            context,
            milestone.id,
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Milestone due soon")
            .setContentText("${milestone.title} is due on ${formatDate(milestone.dueDate)}")
            .setContentIntent(openApp)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()

        NotificationManagerCompat.from(context).notify(milestone.id, notification)
    }

    companion object {
        const val KEY_MILESTONE_ID = "milestone_id"
        const val CHANNEL_ID = "milestone_reminders"
    }
}
