package com.cabtrip.manager.worker

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.cabtrip.manager.data.local.AppDatabase
import com.cabtrip.manager.util.Formatters
import java.util.concurrent.TimeUnit

class ExpiryReminderWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val db = AppDatabase.getInstance(applicationContext)
        val alerts = Formatters.collectExpiryAlerts(
            vehicles = db.vehicleDao().getAll(),
            drivers = db.driverDao().getAll(),
            withinDays = 15
        )
        if (alerts.isNotEmpty()) {
            showNotification(
                title = "${alerts.size} Document Renewal Alert(s)",
                body = alerts.take(3).joinToString(" • ") {
                    if (it.daysLeft <= 0) "${it.title} expired" else "${it.title} (${it.daysLeft}d)"
                }
            )
        }
        return Result.success()
    }

    private fun showNotification(title: String, body: String) {
        val nm = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelId = "cabtrip_reminders"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            nm.createNotificationChannel(
                NotificationChannel(
                    channelId,
                    "Trip & Document Reminders",
                    NotificationManager.IMPORTANCE_DEFAULT
                )
            )
        }
        val notif = NotificationCompat.Builder(applicationContext, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setAutoCancel(true)
            .build()
        nm.notify(1001, notif)
    }

    companion object {
        private const val WORK_NAME = "cabtrip_daily_expiry_check"

        fun schedule(context: Context) {
            val request = PeriodicWorkRequestBuilder<ExpiryReminderWorker>(1, TimeUnit.DAYS).build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        }
    }
}
