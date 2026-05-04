package com.mediremind.app.alarm

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.mediremind.app.MainActivity
import com.mediremind.app.R
import dagger.hilt.android.qualifiers.ApplicationContext
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NotificationHelper @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        const val CHANNEL_ID = "medicine_reminders"
        const val CHANNEL_NAME = "Medicine Reminders"
        const val CHANNEL_DESC = "Notifications for scheduled medicine reminders"
    }

    private val notificationManager =
        context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    init {
        createNotificationChannel()
    }

    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            CHANNEL_NAME,
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = CHANNEL_DESC
            enableVibration(true)
            enableLights(true)
        }
        notificationManager.createNotificationChannel(channel)
    }

    fun showMedicineReminderNotification(
        medicineId: Int,
        medicineName: String,
        dosage: String,
        scheduledTime: Long,
        timeIndex: Int
    ) {
        val notifId = medicineId * 1000 + timeIndex
        val timeStr = SimpleDateFormat("hh:mm a", Locale.getDefault())
            .format(Date(scheduledTime))

        // Full-screen intent (opens app)
        val fullScreenIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("medicine_id", medicineId)
        }
        val fullScreenPendingIntent = PendingIntent.getActivity(
            context, notifId,
            fullScreenIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Action: TAKE
        val takeIntent = Intent(context, NotificationActionReceiver::class.java).apply {
            action = NotificationActionReceiver.ACTION_TAKE
            putExtra(NotificationActionReceiver.EXTRA_MEDICINE_ID, medicineId)
            putExtra(NotificationActionReceiver.EXTRA_SCHEDULED_TIME, scheduledTime)
            putExtra(NotificationActionReceiver.EXTRA_NOTIF_ID, notifId)
        }
        val takePendingIntent = PendingIntent.getBroadcast(
            context, notifId + 1, takeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Action: SKIP
        val skipIntent = Intent(context, NotificationActionReceiver::class.java).apply {
            action = NotificationActionReceiver.ACTION_SKIP
            putExtra(NotificationActionReceiver.EXTRA_MEDICINE_ID, medicineId)
            putExtra(NotificationActionReceiver.EXTRA_SCHEDULED_TIME, scheduledTime)
            putExtra(NotificationActionReceiver.EXTRA_NOTIF_ID, notifId)
        }
        val skipPendingIntent = PendingIntent.getBroadcast(
            context, notifId + 2, skipIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Action: SNOOZE
        val snoozeIntent = Intent(context, NotificationActionReceiver::class.java).apply {
            action = NotificationActionReceiver.ACTION_SNOOZE
            putExtra(NotificationActionReceiver.EXTRA_MEDICINE_ID, medicineId)
            putExtra(NotificationActionReceiver.EXTRA_MEDICINE_NAME, medicineName)
            putExtra(NotificationActionReceiver.EXTRA_DOSAGE, dosage)
            putExtra(NotificationActionReceiver.EXTRA_SCHEDULED_TIME, scheduledTime)
            putExtra(NotificationActionReceiver.EXTRA_NOTIF_ID, notifId)
            putExtra(NotificationActionReceiver.EXTRA_TIME_INDEX, timeIndex)
        }
        val snoozePendingIntent = PendingIntent.getBroadcast(
            context, notifId + 3, snoozeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_medication)
            .setContentTitle("💊 $medicineName")
            .setContentText("Time to take $dosage — $timeStr")
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText("It's time to take your $medicineName ($dosage).\nScheduled: $timeStr")
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setFullScreenIntent(fullScreenPendingIntent, true)
            .setContentIntent(fullScreenPendingIntent)
            .setAutoCancel(true)
            .addAction(R.drawable.ic_check, "✅ Take", takePendingIntent)
            .addAction(R.drawable.ic_skip, "⏭ Skip", skipPendingIntent)
            .addAction(R.drawable.ic_snooze, "⏰ Snooze 10m", snoozePendingIntent)
            .build()

        notificationManager.notify(notifId, notification)
    }

    fun cancelNotification(notifId: Int) {
        notificationManager.cancel(notifId)
    }
}
