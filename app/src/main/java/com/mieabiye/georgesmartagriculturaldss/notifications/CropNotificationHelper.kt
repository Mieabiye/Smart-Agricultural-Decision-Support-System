package com.mieabiye.georgesmartagriculturaldss.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat

object CropNotificationHelper {

    private const val CHANNEL_ID = "crop_activity_reminders"

    fun createNotificationChannel(context: Context) {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            val channel = NotificationChannel(
                CHANNEL_ID,
                "Crop Activity Reminders",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description =
                    "Reminders for upcoming agricultural activities."
            }

            val manager =
                context.getSystemService(
                    Context.NOTIFICATION_SERVICE
                ) as NotificationManager

            manager.createNotificationChannel(channel)
        }
    }

    fun showReminder(
        context: Context,
        cropName: String,
        activityName: String,
        activityId: Int
    ) {

        if (
            Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        createNotificationChannel(context)

        val notification = NotificationCompat.Builder(
            context,
            CHANNEL_ID
        )
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Upcoming Crop Activity")
            .setContentText(
                "$activityName for $cropName is scheduled in 2 days."
            )
            .setStyle(
                NotificationCompat.BigTextStyle().bigText(
                    "$activityName for $cropName is scheduled in 2 days. " +
                            "Please prepare for this activity."
                )
            )
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context)
            .notify(activityId, notification)
    }
}