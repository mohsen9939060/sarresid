package ir.sarresid.app.alerts

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import ir.sarresid.app.MainActivity
import ir.sarresid.app.R

/** ساخت کانال و ارسال اعلان‌ها. */
object NotificationHelper {

    const val CHANNEL_ID = "dues_reminders"
    const val TEST_NOTIFICATION_ID = 9001

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        if (manager.getNotificationChannel(CHANNEL_ID) != null) return
        val channel = NotificationChannel(
            CHANNEL_ID,
            "یادآوری سررسیدها",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "اعلان چک، قسط، قبض و اشتراک‌هایی که نزدیک سررسیدند"
            enableVibration(true)
        }
        manager.createNotificationChannel(channel)
    }

    /** آیا اپ اجازه‌ی نمایش اعلان دارد؟ (روی Android 13 به بعد اجازه‌ی زمان اجرا هم لازم است.) */
    fun canPost(context: Context): Boolean =
        NotificationManagerCompat.from(context).areNotificationsEnabled()

    fun post(context: Context, notificationId: Int, title: String, text: String) {
        if (!canPost(context)) return
        ensureChannel(context)
        val openApp = PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_sarresid)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setContentIntent(openApp)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .build()
        try {
            NotificationManagerCompat.from(context).notify(notificationId, notification)
        } catch (e: SecurityException) {
            // اجازه‌ی اعلان در همین لحظه برداشته شده؛ کاری نمی‌کنیم.
        }
    }

    fun postTest(context: Context) {
        post(
            context,
            TEST_NOTIFICATION_ID,
            "اعلان آزمایشی سررسید",
            "اگر این پیام را می‌بینی، اعلان‌ها روی گوشی تو درست کار می‌کنند."
        )
    }
}
