package com.mieabiye.georgesmartagriculturaldss.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.mieabiye.georgesmartagriculturaldss.data.database.DatabaseProvider
import com.mieabiye.georgesmartagriculturaldss.notifications.CropNotificationHelper

class CropReminderWorker(
    context: Context,
    workerParameters: WorkerParameters
) : CoroutineWorker(context, workerParameters) {

    override suspend fun doWork(): Result {

        val activityId = inputData.getInt(
            KEY_ACTIVITY_ID,
            -1
        )

        val cropName = inputData.getString(
            KEY_CROP_NAME
        ) ?: return Result.failure()

        val activityName = inputData.getString(
            KEY_ACTIVITY_NAME
        ) ?: return Result.failure()

        if (activityId == -1) {
            return Result.failure()
        }

        return try {

            val database = DatabaseProvider.getDatabase(
                applicationContext
            )

            val activity = database.cropActivityDao()
                .getActivityById(activityId)

            if (activity == null || activity.isCompleted) {
                return Result.success()
            }

            CropNotificationHelper.showReminder(
                context = applicationContext,
                cropName = cropName,
                activityName = activityName,
                activityId = activityId
            )

            Result.success()

        } catch (exception: Exception) {

            Result.retry()
        }
    }

    companion object {
        const val KEY_ACTIVITY_ID = "activity_id"
        const val KEY_CROP_NAME = "crop_name"
        const val KEY_ACTIVITY_NAME = "activity_name"
    }
}