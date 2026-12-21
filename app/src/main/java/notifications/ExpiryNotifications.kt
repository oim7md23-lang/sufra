package com.example.sufra.notifications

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
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.example.sufra.MainActivity
import com.example.sufra.data.FoodItem
import com.example.sufra.data.FoodRepository
import com.example.sufra.ui.alertItems
import com.example.sufra.ui.statusOf
import java.util.Calendar
import java.util.concurrent.TimeUnit

/** يعمل في الخلفية: يفحص الأغراض ويرسل إشعاراً إن لزم. */
class ExpiryWorker(ctx: Context, params: WorkerParameters) : Worker(ctx, params) {
    override fun doWork(): Result {
        val soon = alertItems(FoodRepository(applicationContext).load())
        if (soon.isNotEmpty()) Notifier.show(applicationContext, soon)
        return Result.success()
    }
}

object Notifier {
    private const val CHANNEL_ID = "expiry"

    fun ensureChannel(ctx: Context) {
        val channel = NotificationChannel(
            CHANNEL_ID, "تنبيهات الصلاحية", NotificationManager.IMPORTANCE_DEFAULT,
        ).apply { description = "تنبيه قبل انتهاء صلاحية أغراضك" }
        ctx.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    @SuppressLint("MissingPermission")
    fun show(ctx: Context, items: List<FoodItem>) {
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(ctx, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) return

        ensureChannel(ctx)

        val title = if (items.size == 1) {
            "${items[0].name}: ${statusOf(items[0]).text}"
        } else {
            "${items.size} أغراض تحتاج انتباهك"
        }
        val text = items.joinToString("، ") { "${it.name} (${statusOf(it).text})" }

        val open = PendingIntent.getActivity(
            ctx, 0, Intent(ctx, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )

        val notification = NotificationCompat.Builder(ctx, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_popup_reminder)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setContentIntent(open)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(ctx).notify(1, notification)
    }
}

object ExpiryScheduler {
    /** يجدول الفحص يومياً الساعة 9 صباحاً. KEEP: لا يعيد الجدولة إن كانت موجودة. */
    fun schedule(ctx: Context) {
        val now = Calendar.getInstance()
        val next = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 9)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            if (before(now)) add(Calendar.DAY_OF_YEAR, 1)
        }
        val delay = next.timeInMillis - now.timeInMillis

        val request = PeriodicWorkRequestBuilder<ExpiryWorker>(1, TimeUnit.DAYS)
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .build()

        WorkManager.getInstance(ctx).enqueueUniquePeriodicWork(
            "expiry_check", ExistingPeriodicWorkPolicy.KEEP, request,
        )
    }
}