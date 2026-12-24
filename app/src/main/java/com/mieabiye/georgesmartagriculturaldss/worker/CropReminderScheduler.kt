package com.mieabiye.georgesmartagriculturaldss.worker

import android.content.Context
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import java.time.Instant
import java.time.LocalTime
import java.time.ZoneId
import java.util.concurrent.TimeUnit

object CropReminderScheduler {

    fun scheduleReminder(
        context: Context,
        activityId: Int,
        cropName: String,
        activityName: String,
        scheduledDate: Long
    ) {

        val zone = ZoneId.systemDefault()

        // Set the reminder for 9:00 AM, two days before the activity.
        val activityDate = Instant.ofEpochMilli(scheduledDate)
            .atZone(zone)
            .toLocalDate()

        val reminderDateTime = activityDate
            .minusDays(2)
            .atTime(LocalTime.of(9, 0))
            .atZone(zone)

        val reminderTime = reminderDateTime.toInstant().toEpochMilli()
        val delay = reminderTime - System.currentTimeMillis()

        // Do not schedule reminders that are already in the past.
        if (delay <= 0) return

        val inputData = Data.Builder()
            .putInt(
                CropReminderWorker.KEY_ACTIVITY_ID,
                activityId
            )
            .putString(
                CropReminderWorker.KEY_CROP_NAME,
                cropName
            )
            .putString(
                CropReminderWorker.KEY_ACTIVITY_NAME,
                activityName
            )
            .build()

        val reminderRequest =
            OneTimeWorkRequestBuilder<CropReminderWorker>()
                .setInputData(inputData)
                .setInitialDelay(delay, TimeUnit.MILLISECONDS)
                .addTag("crop_activity_$activityId")
                .build()

        WorkManager.getInstance(context).enqueueUniqueWork(
            "crop_reminder_$activityId",
            ExistingWorkPolicy.REPLACE,
            reminderRequest
        )
    }

    fun cancelReminder(
        context: Context,
        activityId: Int
    ) {
        WorkManager.getInstance(context)
            .cancelUniqueWork("crop_reminder_$activityId")
    }
}